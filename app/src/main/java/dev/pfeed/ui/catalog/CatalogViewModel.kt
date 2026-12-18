package dev.pfeed.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.pfeed.data.catalog.CatalogCategoryEntity
import dev.pfeed.data.catalog.CatalogRepository
import dev.pfeed.data.catalog.CatalogRow
import dev.pfeed.data.catalog.FeedPref
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Browse: category → subcategory → feeds, or search across every feed. Everything comes a page at a
 * time from the catalog database; nothing loads the whole catalog.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repo: CatalogRepository,
    savedState: androidx.lifecycle.SavedStateHandle,
) : ViewModel() {
    /** Opened from Search's "feeds for …" row: start on that search. */
    private val startQuery: String? = savedState.get<String>("q")?.takeIf { it.isNotBlank() }

    enum class Sort(val label: String) { POPULAR("Popular"), FRESH("Fresh"), RELIABLE("Reliable") }

    val sync: StateFlow<CatalogRepository.Sync> = repo.sync

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    /** Where you are: null top level, "kink" a top category, "kink/bdsm" a subcategory. */
    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _sort = MutableStateFlow(Sort.POPULAR)
    val sort: StateFlow<Sort> = _sort

    val tops: StateFlow<List<CatalogCategoryEntity>> = repo.generation
        .flatMapLatest { runCatching { repo.dao().tops() }.getOrElse { flowOf(emptyList()) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subs: StateFlow<List<CatalogCategoryEntity>> = _category
        .flatMapLatest { c ->
            val top = c?.substringBefore('/')
            if (top == null) flowOf(emptyList()) else runCatching { repo.dao().subs(top) }.getOrElse { flowOf(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Feeds you follow, at the top of Browse. */
    val followed: StateFlow<List<dev.pfeed.data.catalog.CatalogFeedEntity>> = repo.generation
        .flatMapLatest { runCatching { repo.dao().followed() }.getOrElse { flowOf(emptyList()) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _rows = MutableStateFlow<List<CatalogRow>>(emptyList())
    val rows: StateFlow<List<CatalogRow>> = _rows

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    /** How long the last page took (ms), for the emulator's speed check. */
    @Volatile var lastQueryMs: Long = 0
        private set

    private var end = false
    private var job: Job? = null

    /** Recent searches' first pages (see Snapshot); cleared whenever the catalog changes. */
    private val searchCache = object : LinkedHashMap<String, Snapshot>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Snapshot>?) = size > 16
    }

    init {
        startQuery?.let { setQuery(it) }
        viewModelScope.launch {
            repo.generation.collect {
                synchronized(searchCache) { searchCache.clear() }
                _count.value = repo.feedCount()
                reload()
            }
        }
    }

    fun open(category: String?) {
        _category.value = category
        reload()
    }

    fun setSort(s: Sort) {
        _sort.value = s
        reload()
    }

    fun setQuery(q: String) {
        _query.value = q
        job?.cancel()
        job = viewModelScope.launch {
            delay(250) // typing: search once the typing pauses
            reset()
            loadMore()
        }
    }

    fun retryDownload() {
        viewModelScope.launch(Dispatchers.IO) { repo.downloadFull() }
    }

    private fun reload() {
        job?.cancel()
        job = viewModelScope.launch {
            reset()
            loadMore()
        }
    }

    private fun reset() {
        _rows.value = emptyList()
        end = false
    }

    /** The next page of the current list (category or search). */
    fun loadMore() {
        if (end || _loading.value) return
        val q = _query.value.trim()
        val cat = _category.value
        if (q.isEmpty() && cat == null) return
        _loading.value = true
        viewModelScope.launch {
            val offset = _rows.value.size
            val started = System.nanoTime()
            val page = withContext(Dispatchers.IO) {
                runCatching {
                    val dao = repo.dao()
                    if (q.isNotEmpty()) {
                        val scope = dev.pfeed.domain.filter.HardRules.queryScope(q)
                        if (scope == dev.pfeed.domain.filter.HardRules.Scope.NONE) return@runCatching emptyList()
                        // Staged search (CatalogFeeds.ftsStages): every concept first, then with the least
                        // specific ones dropped, then any of them, so a search always shows something.
                        // The first page is ranked by how well each feed answers; a wider pool is ranked
                        // the same way in the background (rankPool) and replaces it if you haven't scrolled.
                        // A search made a moment ago (typing back, or returning to it): its first page and
                        // where it had got to, without asking the database again.
                        val cached = if (offset == 0) synchronized(searchCache) { searchCache[q] } else null
                        val found = if (cached != null) {
                            restore(cached)
                            cached.firstPage
                        } else {
                            if (offset == 0) startSearch(q)
                            nextSearchPage(dao).let { page -> if (offset == 0) rank(page, effectiveQuery).also { remember(q, it) } else page }
                        }
                        // Asked for something blocked only on real-people content: drawn feeds only.
                        if (scope == dev.pfeed.domain.filter.HardRules.Scope.DRAWN_ONLY) found.filterNot { dev.pfeed.domain.filter.HardRules.isRealSource(it.source, it.host) } else found
                    } else when (_sort.value) {
                        Sort.POPULAR -> dao.page(dev.pfeed.data.catalog.CategoryPages.popular(cat!!, PAGE, offset))
                        Sort.FRESH -> dao.page(dev.pfeed.data.catalog.CategoryPages.fresh(cat!!, PAGE, offset))
                        Sort.RELIABLE -> dao.page(dev.pfeed.data.catalog.CategoryPages.reliable(cat!!, PAGE, offset))
                    }
                }.getOrDefault(emptyList())
            }
            lastQueryMs = (System.nanoTime() - started) / 1_000_000
            if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog page ${page.size} rows in $lastQueryMs ms (${if (q.isNotEmpty()) "search" else "category"})")
            if (q.isNotEmpty()) { if (page.isEmpty() || searchDone()) end = true } else if (page.size < PAGE) end = true
            _rows.value = _rows.value + page.filter(::reachable)
            _relaxed.value = q.isNotEmpty() && relaxedShown
            _nothingFound.value = q.isNotEmpty() && nothingFound
            if (q.isNotEmpty() && offset == 0 && (nothingFound || relaxedShown)) {
                val n = if (nothingFound) 0 else page.size
                launch(Dispatchers.IO) { dev.pfeed.domain.search.SearchGaps.note(q, n, catalog = true) }
            }
            if (q.isNotEmpty() && offset == 0 && page.size == PAGE && stageIdx == 0) rankPool(q)
            _loading.value = false
        }
    }

    /** Feeds from a site that's blocked where you are (and no proxy is set) stay out of sight. */
    private fun reachable(row: CatalogRow): Boolean =
        dev.pfeed.source.net.AppProxy.config.active || !dev.pfeed.source.net.GeoBlock.isBlocked(row.host)

    // ── staged search ──
    private var stages: List<dev.pfeed.domain.catalog.CatalogFeeds.Stage> = emptyList()
    /** Offsets of the side-by-side stages (each concept on its own), and which of them are used up. */
    private val sideOffsets = HashMap<Int, Int>()
    private val sideDone = HashSet<Int>()
    private var stageIdx = 0
    private var stageOffset = 0
    private val seen = HashSet<String>()
    private val pending = ArrayDeque<CatalogRow>()
    private var relaxedShown = false
    private var nothingFound = false
    private val _nothingFound = MutableStateFlow(false)
    /** Not one word of the search is in the catalog: the list shows the best feeds overall. */
    val noMatch: StateFlow<Boolean> = _nothingFound
    private val _relaxed = MutableStateFlow(false)
    /** The list shows close matches too: not every word of the search could be found together. */
    val relaxed: StateFlow<Boolean> = _relaxed

    /** The search as run, after typo correction against the catalog's own words ([corrected]). */
    private var effectiveQuery = ""
    private val _corrected = MutableStateFlow<String?>(null)
    /** Set when a word wasn't in the catalog and a close one was used instead: the search as run. */
    val corrected: StateFlow<String?> = _corrected

    /** Where a search had got to after its first page, to pick it up again at once. */
    private class Snapshot(
        val firstPage: List<CatalogRow>, val stages: List<dev.pfeed.domain.catalog.CatalogFeeds.Stage>, val stageIdx: Int, val stageOffset: Int,
        val sideOffsets: Map<Int, Int>, val sideDone: Set<Int>, val seen: Set<String>, val pending: List<CatalogRow>,
        val relaxed: Boolean, val nothing: Boolean, val effective: String, val corrected: String?,
    )


    private fun remember(q: String, firstPage: List<CatalogRow>) {
        val snap = Snapshot(firstPage, stages, stageIdx, stageOffset, HashMap(sideOffsets), HashSet(sideDone), HashSet(seen), pending.toList(), relaxedShown, nothingFound, effectiveQuery, _corrected.value)
        synchronized(searchCache) { searchCache[q] = snap }
    }

    private fun restore(s: Snapshot) {
        stages = s.stages; stageIdx = s.stageIdx; stageOffset = s.stageOffset
        sideOffsets.clear(); sideOffsets.putAll(s.sideOffsets)
        sideDone.clear(); sideDone.addAll(s.sideDone)
        seen.clear(); seen.addAll(s.seen)
        pending.clear(); pending.addAll(s.pending)
        relaxedShown = s.relaxed; nothingFound = s.nothing; effectiveQuery = s.effective; _corrected.value = s.corrected
    }

    private suspend fun startSearch(q: String) {
        // A plain word that's nowhere in the catalog (and not slang the dictionary knows): the
        // closest word that is, so a typo still finds what was meant.
        var run = q
        for (c in dev.pfeed.domain.search.QueryPlan.of(q).concepts) {
            if (c.alternatives.size > 1 || c.typed.length < 4 || c.typed.any { !it.isLetter() }) continue
            if (repo.hasWord(c.typed)) continue
            val fix = repo.closestWord(c.typed) ?: continue
            run = run.replace(Regex("(?i)\\b" + Regex.escape(c.typed) + "\\b"), fix)
        }
        effectiveQuery = run
        _corrected.value = run.takeIf { !it.equals(q, ignoreCase = true) }
        stages = dev.pfeed.domain.catalog.CatalogFeeds.ftsStages(run)
        stageIdx = 0
        stageOffset = 0
        sideOffsets.clear()
        sideDone.clear()
        seen.clear()
        pending.clear()
        relaxedShown = false
        nothingFound = false
    }

    private fun searchDone() = pending.isEmpty() &&
        (stageIdx >= stages.size || (stages[stageIdx].interleave && (stageIdx until stages.size).all { !stages[it].interleave || it in sideDone }))

    /** Up to [PAGE] more matches: what's waiting first, then the current stage, then the looser ones. */
    private suspend fun nextSearchPage(dao: dev.pfeed.data.catalog.CatalogDao): List<CatalogRow> {
        val out = ArrayList<CatalogRow>()
        while (out.size < PAGE && pending.isNotEmpty()) out += pending.removeFirst()
        while (out.size < PAGE && stageIdx < stages.size) {
            if (stages[stageIdx].interleave) {
                // Each concept on its own, side by side: a slice of each per round, so every part of
                // the search is on the page.
                val side = (stageIdx until stages.size).filter { stages[it].interleave && it !in sideDone }
                if (side.isEmpty()) { stageIdx = stages.size; break }
                val slice = maxOf(6, PAGE / side.size)
                for (i in side) {
                    val off = sideOffsets[i] ?: 0
                    val got = dao.search(stages[i].sql, slice, off)
                    sideOffsets[i] = off + got.size
                    if (got.size < slice) sideDone += i
                    got.forEach { if (seen.add(it.id)) { out += it; relaxedShown = true } }
                }
                continue
            }
            val got = dao.search(stages[stageIdx].sql, PAGE, stageOffset)
            stageOffset += got.size
            got.forEach { if (seen.add(it.id)) { out += it; if (stageIdx > 0) relaxedShown = true } }
            if (got.size < PAGE) { stageIdx++; stageOffset = 0 }
        }
        // Not one word of it is in the catalog: the best feeds overall, rather than an empty page.
        if (out.isEmpty() && seen.isEmpty() && stageIdx >= stages.size && !nothingFound) {
            nothingFound = true
            relaxedShown = true
            dao.top(PAGE, 0).forEach { if (seen.add(it.id)) out += it }
        }
        return out
    }

    /**
     * Best answer first: feeds with every concept of the search (by any of its words) before those
     * with fewer, then by how the name reads (exact, starts with, contains), then the catalog's order.
     */
    private fun rank(rows: List<CatalogRow>, q: String): List<CatalogRow> {
        val plan = dev.pfeed.domain.search.QueryPlan.of(q)
        return rows.withIndex()
            .sortedWith(compareBy({ -coverage(it.value, plan) }, { altRank(it.value, plan) }, { dev.pfeed.domain.catalog.CatalogFeeds.nameTier(it.value.name, q) }, { it.index }))
            .map { it.value }
    }

    /**
     * How directly a feed's name answers: for each concept, the position of the first alternative
     * found in the name (the word typed is 0, its meanings after), summed; a concept not in the name
     * counts as far down. "pawg" ranks a feed named "pawg" before "big ass" before "thick".
     */
    private fun altRank(row: CatalogRow, plan: dev.pfeed.domain.search.QueryPlan): Int {
        val words = dev.pfeed.domain.reco.QueryMatch.tokens(row.name)
        return plan.concepts.sumOf { c ->
            c.alternatives.indexOfFirst { alt -> dev.pfeed.domain.reco.QueryMatch.tokens(alt).let { t -> t.isNotEmpty() && t.all { it in words } } }
                .let { if (it < 0) 20 else it }
        }
    }

    /** How many of the plan's concepts a feed's name and categories have (any alternative counts). */
    private fun coverage(row: CatalogRow, plan: dev.pfeed.domain.search.QueryPlan): Int {
        val words = HashSet(dev.pfeed.domain.reco.QueryMatch.tokens(row.name + " " + row.categories.replace('/', ' ').replace('-', ' ')))
        return plan.concepts.count { c -> c.alternatives.any { alt -> dev.pfeed.domain.reco.QueryMatch.tokens(alt).let { t -> t.isNotEmpty() && t.all { it in words } } } }
    }

    /** Ranks the first [RANK_POOL] full matches and shows the best of them, unless you've moved on. */
    private fun rankPool(q: String) {
        viewModelScope.launch {
            val started = System.nanoTime()
            val match = stages.firstOrNull()?.sql ?: return@launch
            val pool = withContext(Dispatchers.IO) {
                runCatching {
                    val rows = repo.dao().search(match, RANK_POOL, 0)
                    val scope = dev.pfeed.domain.filter.HardRules.queryScope(q)
                    if (scope == dev.pfeed.domain.filter.HardRules.Scope.DRAWN_ONLY) rows.filterNot { dev.pfeed.domain.filter.HardRules.isRealSource(it.source, it.host) } else rows
                }.getOrDefault(emptyList())
            }
            if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog search pool ${pool.size} rows in ${(System.nanoTime() - started) / 1_000_000} ms")
            // Only while the same search is showing just its first page.
            if (_query.value.trim() != q || _rows.value.size > PAGE || pool.size <= PAGE || _loading.value) return@launch
            val ranked = rank(pool, effectiveQuery)
            // The rest of the pool is served next, then stage 0 continues after it.
            seen.clear(); pending.clear()
            ranked.forEach { seen.add(it.id) }
            pending.addAll(ranked.drop(PAGE))
            stageIdx = 0
            stageOffset = pool.size
            if (pool.size < RANK_POOL) { stageIdx = 1; stageOffset = 0 }
            _rows.value = ranked.filter(::reachable).take(PAGE)
            remember(q, ranked.take(PAGE))
            end = false
        }
    }

    /**
     * A search for feeds like [row]: its name plus the subject of its main category, run through the
     * same smart search (slang, synonyms, closest matches) as anything typed.
     */
    fun moreLike(row: CatalogRow): String {
        val sub = row.categories.split(',').firstOrNull { it.contains('/') }?.substringAfter('/')?.replace('-', ' ')
        return listOfNotNull(row.name.removePrefix("#").removePrefix("@"), sub).distinctBy { it.lowercase() }.joinToString(" ")
    }

    /** Follow, mute or hide a feed (null clears it). */
    fun setFeedPref(row: CatalogRow, pref: FeedPref?) {
        viewModelScope.launch {
            repo.setPref(row.id, pref)
            if (pref == FeedPref.HIDE) _rows.value = _rows.value.filterNot { it.id == row.id }
            else _rows.value = _rows.value.map { if (it.id == row.id) it.copy(pref = pref?.code) else it }
        }
    }

    /** Hide everything from a feed's site (it stays hidden through catalog updates). */
    fun hideSource(row: CatalogRow) {
        viewModelScope.launch {
            repo.setPref(FeedPref.sourceTarget(row.source, row.host), FeedPref.HIDE)
            _rows.value = _rows.value.filterNot { it.source == row.source && it.host == row.host }
        }
    }

    companion object {
        const val PAGE = 60
        /** How many search matches are ranked by name before the first page is shown. */
        const val RANK_POOL = 400

        fun ftsQuery(q: String): String? = dev.pfeed.domain.catalog.CatalogFeeds.ftsQuery(q)
    }
}
