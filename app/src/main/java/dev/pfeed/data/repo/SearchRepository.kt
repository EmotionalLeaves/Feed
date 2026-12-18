package dev.pfeed.data.repo

import dev.pfeed.data.settings.SettingsRepository
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.reco.Deduplicator
import dev.pfeed.domain.reco.Features
import dev.pfeed.domain.reco.Ranker
import dev.pfeed.source.SourceAdapter
import dev.pfeed.source.SourceRegistry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Progress of one search. [items] grows as sources answer; [pending] is how many are still working.
 */
data class SearchResult(
    val items: List<MediaItem>,
    val errors: List<String>,
    val elapsedMs: Long,
    val pending: Int = 0,
    val sourcesWithResults: Int = 0,
    /** How long each source took to answer (or give up), for diagnostics. */
    val timings: Map<String, Long> = emptyMap(),
) {
    val done: Boolean get() = pending == 0
}

/**
 * Fans a query out to every enabled source in parallel and streams results back as each one
 * answers, so the fast sources show up immediately instead of everything waiting on the slowest.
 * Each source itself searches all of its servers in parallel with per-server deadlines; here each
 * source gets up to [MAX_PER_SOURCE] results (several pages) within [PER_SOURCE_TIMEOUT_MS].
 */
/** One source's results merged in: what to build the shown list from (see SearchRepository.search). */
private class Merged(
    val show: List<MediaItem>,
    val scores: Map<String, Double>,
    val errors: List<String>,
    val pending: Int,
    val withResults: Int,
    val timings: Map<String, Long>,
    val seq: Int,
)

@Singleton
class SearchRepository @Inject constructor(
    private val registry: SourceRegistry,
    private val blocks: BlockRepository,
    private val signals: SignalRepository,
    private val settings: SettingsRepository,
    private val hasher: ThumbnailHasher,
) {
    fun search(query: String): Flow<SearchResult> = channelFlow {
        val started = System.currentTimeMillis()
        // Hard content rules: a query blocked everywhere gets no results at all; one blocked only on
        // real-people content searches only the drawn sources (their items are still checked).
        val scope = dev.pfeed.domain.filter.HardRules.queryScope(query)
        if (scope == dev.pfeed.domain.filter.HardRules.Scope.NONE) {
            send(SearchResult(emptyList(), emptyList(), 0))
            return@channelFlow
        }
        val adapters = registry.enabledAdapters().filter {
            scope == dev.pfeed.domain.filter.HardRules.Scope.ALL || !dev.pfeed.domain.filter.HardRules.isRealSource(it.id)
        }
        if (adapters.isEmpty()) {
            send(SearchResult(emptyList(), listOf("No sources enabled"), 0))
            return@channelFlow
        }
        val blocklist = blocks.current()
        val aff = signals.affinities()
        val ranker = Ranker(settings.get().weights.copy(exploration = 0.0))
        val now = Instant.now()
        val q = query.trim().lowercase()
        // The sites get the words they know: emoji as their meaning, typos corrected (QueryPlan).
        val siteQuery = dev.pfeed.domain.search.QueryPlan.of(query).siteQuery.ifBlank { query.trim() }
        val qTag = Features.normalizeTag(q)
        val words = q.split(Regex("\\s+")).filter { it.length >= 2 }

        // Final ordering. An item that actually matches the query always ranks above one that
        // doesn't, however well the non-match suits your taste; taste and quality only order items
        // within the same tier. This keeps unrelated-but-on-taste videos from floating to the top.
        fun relevance(item: MediaItem, match: Double): Double = when {
            match >= dev.pfeed.domain.reco.QueryMatch.MATCH -> MATCH_TIER + match * 10.0 + ranker.baseScore(item, aff.tags, aff.creators, now)
            match > 0 -> PARTIAL_TIER + match * 10.0 + ranker.baseScore(item, aff.tags, aff.creators, now)
            else -> ranker.baseScore(item, aff.tags, aff.creators, now)
        }

        val lock = Mutex()
        // Each result is scored once. Sorting with relevance() as the comparator key re-scored items
        // on every comparison, on every update: enough work to starve the whole background pool
        // (measured: empty sources taking 9 s to answer, deadlines firing 40 s late).
        val scores = HashMap<String, Double>()
        val matched = HashSet<String>()
        val partial = HashSet<String>()
        val collected = ArrayList<MediaItem>()
        val errors = ArrayList<String>()
        var pending = adapters.size
        var withResults = 0
        val timings = LinkedHashMap<String, Long>()
        var lastEmit = 0L
        var emitSeq = 0
        var sentSeq = 0
        val emitLock = Mutex()

        var trailing = false
        // Under [lock]: the list to show, from everything merged so far.
        fun buildMerged(): Merged {
            lastEmit = System.currentTimeMillis()
            // Partial matches (some of the words) fill in only while real matches are few, and
            // items with nothing in common with the query show only if nothing matches at all.
            val show = when {
                matched.size >= MIN_MATCHES -> collected.filter { it.key in matched }
                matched.isNotEmpty() || partial.isNotEmpty() -> collected.filter { it.key in matched || it.key in partial }
                else -> collected.toList()
            }
            return Merged(show, HashMap(scores), errors.toList(), pending, withResults, LinkedHashMap(timings), ++emitSeq)
        }
        // Outside [lock]: dedup, collapse and mix, then send; an older list that finishes after a
        // newer one isn't sent.
        suspend fun emit(merged: Merged) {
            val snapshot = emitLock.withLock {
                if (merged.seq < sentSeq) return@withLock null
                sentSeq = merged.seq
                // Search is latency-bound: dedup on titles/durations plus any hashes already memoised.
                val unique = Deduplicator().filter(merged.show, hasher.cached(merged.show))
                // One scene, one row: the same upload from another site (or another cut of it)
                // often has a slightly different title, so the hash/title dedup above misses it.
                val once = collapseScenes(unique.sortedByDescending { merged.scores[it.key] ?: 0.0 })
                SearchResult(
                    items = mixSources(once),
                    errors = merged.errors,
                    elapsedMs = System.currentTimeMillis() - started,
                    pending = merged.pending,
                    sourcesWithResults = merged.withResults,
                    timings = merged.timings,
                )
            } ?: return
            send(snapshot)
        }

        send(SearchResult(emptyList(), emptyList(), 0, pending = pending))
        adapters.forEach { a ->
            launch {
                val t0 = System.currentTimeMillis()
                val r = searchOne(a, siteQuery)
                val arrived = System.currentTimeMillis() - t0
                // Merging this source's results is quick and done under the lock; building the shown
                // list (dedup, scene collapse, mixing) is the heavy part, so it runs outside it, and at
                // most every EMIT_EVERY_MS while sources are still answering. A source no longer waits
                // behind the others' list-building to be counted.
                val merged = lock.withLock {
                    timings[a.id] = arrived
                    // How long sources waited to start: high means the search's own threads were busy.
                    timings["queued"] = maxOf(timings["queued"] ?: 0L, t0 - started)
                    pending--
                    r.onSuccess { list ->
                        val allowed = list.filter(blocklist::allows)
                        if (allowed.isNotEmpty()) withResults++
                        collected += allowed
                        allowed.forEach { item ->
                            if (item.key !in scores) {
                                // Image boards search by tag with their own aliases ("boobs" finds "breasts"):
                                // what they return is a match even when the words differ.
                                val m = queryMatchScore(item, q, qTag, words).let { if (a.id == "booru" || a.id == "philomena") maxOf(it, dev.pfeed.domain.reco.QueryMatch.MATCH) else it }
                                if (m >= dev.pfeed.domain.reco.QueryMatch.MATCH) matched += item.key
                                else if (m > 0) partial += item.key
                                scores[item.key] = relevance(item, m)
                            }
                        }
                    }.onFailure { e -> errors += "${a.displayName}: ${e.message ?: "failed"}" }
                    val now = System.currentTimeMillis()
                    if (pending > 0 && now - lastEmit < EMIT_EVERY_MS) {
                        // Shown a moment ago: these results go out with the next list, or in a moment.
                        if (!trailing) {
                            trailing = true
                            launch {
                                while (true) {
                                    kotlinx.coroutines.delay(EMIT_EVERY_MS)
                                    val late = lock.withLock {
                                        if (System.currentTimeMillis() - lastEmit < EMIT_EVERY_MS) null
                                        else { trailing = false; buildMerged() }
                                    }
                                    if (late != null) { emit(late); break }
                                }
                            }
                        }
                        return@withLock null
                    }
                    buildMerged()
                } ?: return@launch
                emit(merged)
            }
        }
    }.flowOn(SEARCH_THREADS) // off the UI thread, and off the shared CPU pool: a feed busy parsing pages can't delay search for seconds

    /**
     * One source's results within [PER_SOURCE_TIMEOUT_MS], hard. The work runs detached and is only
     * awaited for that long: a source busy parsing (or ignoring cancellation) can't hold the search
     * past its budget, and whatever pages it already returned are kept.
     */
    private suspend fun searchOne(a: SourceAdapter, query: String): Result<List<MediaItem>> {
        val got = java.util.Collections.synchronizedList(ArrayList<MediaItem>())
        var failure: Exception? = null
        val work = detached.async {
            var cursor: String? = null
            do {
                val page = try {
                    a.search(query, cursor)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (got.isEmpty()) failure = e
                    break
                }
                got += page.items
                cursor = page.nextCursor
            } while (cursor != null && got.size < MAX_PER_SOURCE)
        }
        val finished = withTimeoutOrNull(PER_SOURCE_TIMEOUT_MS) { work.await(); true }
        if (finished == null) work.cancel()
        val items = synchronized(got) { got.toList() }
        return when {
            items.isNotEmpty() -> Result.success(items)
            failure != null -> Result.failure(failure!!)
            finished == null -> Result.failure(Exception("didn't answer in time"))
            else -> Result.success(emptyList())
        }
    }

    /** Where per-source search work runs, outside the search's own scope (see [searchOne]). */
    private val detached = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)

    /**
     * Best first, but no more than [MAX_RUN] in a row from one source: the grid's first screen shows
     * every site that answered rather than a block of one (the order within each source is kept).
     */
    internal fun mixSources(sorted: List<MediaItem>): List<MediaItem> = mixForTest(sorted)

    companion object {
        /**
         * Drops a video when a stronger-scored one with the same scene is already kept: same title
         * words (filler ignored) and a close duration, so another site's copy or re-cut of a scene
         * doesn't show twice. [sorted] must be best-first; weak-titled videos and non-videos are kept.
         */
        internal fun collapseScenes(sorted: List<MediaItem>): List<MediaItem> {
            val seen = HashMap<String, MutableList<Pair<Set<String>, Int?>>>()
            return sorted.filter { item ->
                if (item.type != dev.pfeed.domain.model.MediaType.VIDEO) return@filter true
                val w = dev.pfeed.domain.reco.SameVideo.words(item.title)
                if (w.size < SCENE_MIN_WORDS) return@filter true
                val bucket = (item.durationSec ?: -1) / SCENE_DUR_BUCKET
                // Group by the longest title word: stable when a site adds short noise like "hd" or
                // "4k", so copies still land in the same group to be compared.
                val key = w.filter { !it.all(Char::isDigit) }.maxByOrNull { it.length } ?: return@filter true
                val group = seen.getOrPut(key) { mutableListOf() }
                val nums = w.filter { it.all(Char::isDigit) }.toSet()
                val dup = group.any { (ws, dur) ->
                    // Different numbers (part 1 vs 2, episode 11 vs 12) mean different videos.
                    val wnums = ws.filter { it.all(Char::isDigit) }.toSet()
                    if (nums.isNotEmpty() && wnums.isNotEmpty() && nums != wnums) return@any false
                    val a = w - nums; val b = ws - wnums
                    val shared = a.count { it in b }
                    val sameDur = item.durationSec == null || dur == null || kotlin.math.abs(bucket - (dur / SCENE_DUR_BUCKET)) <= 1
                    shared >= SCENE_MIN_WORDS && shared.toDouble() / (a.size + b.size - shared) >= SCENE_JACCARD && sameDur
                }
                if (dup) false else { group += w to item.durationSec; true }
            }
        }

        private const val SCENE_MIN_WORDS = 4
        private const val SCENE_JACCARD = 0.6
        private const val SCENE_DUR_BUCKET = 60

        /**
         * How well [item] answers the query (0 = the query appears nowhere in it). A word counts
         * when it is in the title, a tag or a credited performer; works for one word or several.
         */
        /** How well [item] answers [q]; see [dev.pfeed.domain.reco.QueryMatch]. */
        @Suppress("UNUSED_PARAMETER")
        internal fun queryMatchScore(item: MediaItem, q: String, qTag: String, words: List<String>): Double =
            dev.pfeed.domain.reco.QueryMatch.score(item, q)

        /** See [mixSources]. */
        internal fun mixForTest(sorted: List<MediaItem>): List<MediaItem> {
            val queue = ArrayList(sorted)
            val out = ArrayList<MediaItem>(sorted.size)
            while (queue.isNotEmpty()) {
                val runSource = out.takeLast(MAX_RUN).map { it.sourceId }.distinct().singleOrNull()?.takeIf { out.size >= MAX_RUN }
                val i = if (runSource == null) 0 else queue.indexOfFirst { it.sourceId != runSource }.takeIf { it >= 0 } ?: 0
                out += queue.removeAt(i)
            }
            return out
        }

        /** Score floor for an item that matches the query, above any taste-only score. */
        private const val MATCH_TIER = 1000.0
        /** While sources are still answering, the shown list is rebuilt at most this often. */
        private const val EMIT_EVERY_MS = 300L
        /** Score floor for an item with some of the query's words: below every real match. */
        private const val PARTIAL_TIER = 500.0
        /** Once this many results genuinely match, stop showing the taste-only also-rans. */
        private const val MIN_MATCHES = 10

        private const val PER_SOURCE_TIMEOUT_MS = 14_000L
        private const val MAX_PER_SOURCE = 150
        private const val MAX_RUN = 2

        /** The search's own small pool (IO-backed, so feed work on Default can't queue it). */
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        private val SEARCH_THREADS = kotlinx.coroutines.Dispatchers.IO.limitedParallelism(3)
    }
}
