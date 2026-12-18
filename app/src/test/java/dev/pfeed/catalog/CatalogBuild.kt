package dev.pfeed.catalog

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.pfeed.data.db.CredentialDao
import dev.pfeed.data.db.CredentialEntity
import dev.pfeed.data.repo.BooruKeys
import dev.pfeed.data.settings.SettingsRepository
import dev.pfeed.di.AppModule
import dev.pfeed.domain.catalog.CatalogFeed
import dev.pfeed.domain.catalog.Taxonomy
import dev.pfeed.domain.filter.Blocklist
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.source.booru.BooruAdapter
import dev.pfeed.source.net.CachingAdapter
import dev.pfeed.source.net.HttpJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.exp
import kotlin.math.ln

/**
 * The catalog builder. Runs on CI (catalog.yml) as a JVM test over the app's own adapters, so a feed
 * that passes its health check here is fetched by exactly the same code in the app:
 *
 *   ./gradlew testDebugUnitTest --tests dev.pfeed.catalog.CatalogBuild -Pcatalog.out=build/catalog \
 *       [-Pcatalog.previous=catalog.db] [-Pcatalog.minutes=150] [-Pcatalog.perHost=400] [-Pcatalog.sources=danbooru.donmai.us,e621.net]
 *
 * For each site: discover feeds from its own index, health-check each one (loads, has items once the
 * content rules are applied, newest item within 30 days), drop duplicates (same first items), label
 * them with the shared categories, score them, and merge with the previous build (feeds checked
 * recently are carried over; a site that's down keeps its feeds until they're 30 days stale). Writes
 * catalog.db(.gz), delta.json.gz, summary.md and stats.json to catalog.out. Skipped (not failed)
 * when catalog.out isn't set, so ordinary test runs never touch the network.
 */
class CatalogBuild {

    @Serializable
    data class Stats(
        val version: Long,
        /** The build this one's delta starts from (0: none). */
        val fromVersion: Long = 0,
        val feeds: Int,
        val unchecked: Int = 0,
        val sources: Int,
        val perHost: Map<String, Int>,
        val perTopCategory: Map<String, Int>,
        val added: Int,
        val removed: Int,
        val checked: Int,
        val passed: Int,
        val broken: List<String>,
        val minutes: Long,
    )

    /** What one shard's checks found: merged by the merge job (or straight away in a single run). */
    @Serializable
    data class Partial(
        val fresh: List<CatalogFeed>,
        val checkedIds: List<String>,
        val erroredIds: List<String>,
        val perHostReport: Map<String, String>,
        val broken: List<String>,
        val checked: Int,
        val passed: Int,
        /** How long the shard took (the merge reports the longest). */
        val minutes: Long = 0,
    )

    private class Outcome(val feed: CatalogFeed?, val keys: List<String>, val error: Boolean, val why: String? = null, val creators: List<String> = emptyList())

    private object NoBlocks : dev.pfeed.data.db.BlockDao {
        override fun all() = kotlinx.coroutines.flow.flowOf(emptyList<dev.pfeed.data.db.BlockEntity>())
        override suspend fun allOnce() = emptyList<dev.pfeed.data.db.BlockEntity>()
        override suspend fun upsert(row: dev.pfeed.data.db.BlockEntity) = Unit
        override suspend fun delete(kind: String, value: String) = Unit
        override suspend fun deleteKind(kind: String) = Unit
    }

    private object NoCredentials : CredentialDao {
        override suspend fun get(sourceId: String): CredentialEntity? = null
        override suspend fun upsert(row: CredentialEntity) = Unit
        override suspend fun delete(sourceId: String) = Unit
    }

    @Test
    fun build() = runBlocking(Dispatchers.IO) {
        val outPath = System.getProperty("catalog.out")
        assumeTrue("catalog.out not set: catalog builder skipped", !outPath.isNullOrBlank())
        val out = File(outPath!!).apply { mkdirs() }
        val minutes = System.getProperty("catalog.minutes")?.toLongOrNull() ?: 150L
        val perHostLimit = System.getProperty("catalog.perHost")?.toIntOrNull() ?: 400
        val onlySources = System.getProperty("catalog.sources")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        val started = System.currentTimeMillis()
        val deadline = started + minutes * 60_000L
        val now = started / 1000
        val version = now

        val json = AppModule.json()
        val http = HttpJson(AppModule.okHttp(), json)
        val tmp = File(out, "tmp").apply { mkdirs() }
        val settings = SettingsRepository(PreferenceDataStoreFactory.create { File(tmp, "settings.preferences_pb") }, json)
        val booru = BooruAdapter(settings, http, json, BooruKeys(NoCredentials, json))
        val tube = dev.pfeed.source.tube.TubeAdapter(http, dev.pfeed.data.repo.BlockRepository(NoBlocks, settings), settings)
        val redgifs = dev.pfeed.source.redgifs.RedgifsAdapter(http)
        val philomena = dev.pfeed.source.philomena.PhilomenaAdapter(http)
        val mastodon = dev.pfeed.source.mastodon.MastodonAdapter(settings, http, json)
        val nhentai = dev.pfeed.source.nhentai.NhentaiAdapter(http)
        val blocklist = Blocklist()

        val (prevVersion, previousAll) = CatalogStore.read(System.getProperty("catalog.previous")?.let(::File))
        // Site navigation picked up as names ("Home", "Videos") isn't a feed: such entries are dropped.
        val previous = previousAll.filterValues { !isJunkName(it.name) }
        println("CATALOG previous build: $prevVersion with ${previousAll.size} feeds (${previousAll.size - previous.size} navigation words dropped)")
        // full: check and publish in one run. partial: check these sites and write partial.json.gz (a
        // matrix shard). merge: read every shard's partial (catalog.partials) and publish.
        val mode = System.getProperty("catalog.mode") ?: "full"

        data class Site(val discovery: Discovery, val adapter: CachingAdapter, val concurrency: Int, val spacingMs: Long)
        // Hashtags for the fediverse servers: the app's own, then the tube sites' best tag names.
        val fediTags = dev.pfeed.data.settings.SourceCatalog.mastodonTags + previous.values.asSequence()
            .filter { it.source == "tube" && it.verified && (it.kind == dev.pfeed.domain.catalog.FeedKind.TAG.code || it.kind == dev.pfeed.domain.catalog.FeedKind.CATEGORY.code) }
            .sortedByDescending { it.score }.map { it.name }.distinctBy { it.lowercase() }.take(400).toList()
        val sites = listOf<Site>(
            Site(BooruTagDiscovery("danbooru.donmai.us", BooruTagDiscovery.Engine.DANBOORU, http, json), booru, 2, 250),
            Site(BooruTagDiscovery("aibooru.online", BooruTagDiscovery.Engine.DANBOORU, http, json), booru, 2, 250),
            Site(BooruTagDiscovery("e621.net", BooruTagDiscovery.Engine.E621, http, json), booru, 1, 1_100),
            Site(BooruTagDiscovery("e6ai.net", BooruTagDiscovery.Engine.E621, http, json), booru, 1, 1_100),
            Site(BooruTagDiscovery("yande.re", BooruTagDiscovery.Engine.MOEBOORU, http, json), booru, 2, 400),
            Site(BooruTagDiscovery("konachan.com", BooruTagDiscovery.Engine.MOEBOORU, http, json), booru, 2, 400),
            Site(GelbooruTagDiscovery("gelbooru.com", http, json), booru, 2, 500),
            Site(GelbooruTagDiscovery("tbib.org", http, json), booru, 2, 500),
            Site(GelbooruTagDiscovery("xbooru.com", http, json), booru, 2, 500),
            Site(GelbooruTagDiscovery("realbooru.com", http, json), booru, 2, 500),
            Site(GelbooruTagDiscovery("hypnohub.net", http, json), booru, 2, 500),
        ).plus(TubeIndexDiscovery.sites(http).map { Site(it, tube, 2, 700) })
            .plus(TubeIndexDiscovery.searchOnly(http).map { Site(it, tube, 2, 700) })
            .plus(Site(RedgifsDiscovery(http), redgifs, 1, 2_500))
            .plus(dev.pfeed.source.philomena.PhilomenaAdapter.HOSTS.keys.map { Site(PhilomenaDiscovery(it, http), philomena, 1, 800) })
            .plus(dev.pfeed.data.settings.SourceCatalog.MASTODON_HOSTS.map { Site(MastodonDiscovery(it, json, fediTags), mastodon, 1, 1_500) })
            // nhentai paces itself (about ten searches a minute), so no spacing of its own here.
            .plus(Site(NhentaiDiscovery(http), nhentai, 1, 0))
            .filter { onlySources == null || it.discovery.host in onlySources }
        println("CATALOG sites: " + sites.joinToString { it.discovery.host })

        var shardMinutes = 0L
        val fresh = ConcurrentHashMap<String, CatalogFeed>()
        val erroredIds = ConcurrentHashMap.newKeySet<String>()
        val checkedIds = ConcurrentHashMap.newKeySet<String>()
        val checked = AtomicInteger()
        val passed = AtomicInteger()
        val broken = ConcurrentHashMap.newKeySet<String>()
        val perHostReport = ConcurrentHashMap<String, String>()
        val discovered = ConcurrentHashMap<String, List<Candidate>>()

        if (mode == "merge") {
            val dir = File(System.getProperty("catalog.partials") ?: error("catalog.partials not set"))
            val files = dir.walkTopDown().filter { it.isFile && it.name == "partial.json.gz" }.toList()
            println("CATALOG merging ${files.size} shards")
            for (f in files) {
                val part = json.decodeFromString(Partial.serializer(), java.util.zip.GZIPInputStream(f.inputStream()).bufferedReader().readText())
                part.fresh.forEach { fresh[it.id] = it }
                checkedIds += part.checkedIds; erroredIds += part.erroredIds
                perHostReport += part.perHostReport; broken += part.broken
                checked.addAndGet(part.checked); passed.addAndGet(part.passed)
                shardMinutes = maxOf(shardMinutes, part.minutes)
            }
        } else {

        // Tube sites share their performers: a performer found on one site is also looked up on the
        // others (each site's own search for them is a feed of its own), once every tube site's first
        // pass is done.
        val tubeSiteCount = sites.count { it.discovery is TubeIndexDiscovery }
        val tubeArrived = AtomicInteger()
        val tubeBarrier = kotlinx.coroutines.CompletableDeferred<Unit>()
        fun tubeArrive() { if (tubeArrived.incrementAndGet() >= tubeSiteCount) tubeBarrier.complete(Unit) }
        coroutineScope {
            sites.map { site ->
                async {
                    val host = site.discovery.host
                    val candidates = runCatching { site.discovery.discover(perHostLimit) }.getOrElse {
                        println("CATALOG $host discovery failed: ${it.message}")
                        emptyList()
                    }
                    println("CATALOG $host: ${candidates.size} candidates")
                    discovered[host] = candidates
                    val searchOnly = (site.discovery as? TubeIndexDiscovery)?.indexes?.isEmpty() == true
                    if (candidates.isEmpty() && !searchOnly) {
                        broken += "$host (its index answered nothing)"
                        // A tube site still searches for the other sites' names below, even when its
                        // own index didn't answer.
                        if (site.discovery !is TubeIndexDiscovery) return@async
                    }
                    val gate = Semaphore(site.concurrency)
                    // Which kept feeds each item opened, for duplicate detection within the site.
                    val feedsByKey = HashMap<String, MutableList<String>>()
                    val lock = Any()
                    var hostChecked = 0
                    var hostPassed = 0
                    var hostErrors = 0
                    var whyShown = 0
                    var pausedUntil = 0L
                    // Creators seen in this site's feeds (RedGIFs: each creator is a feed of their own).
                    val creatorCounts = ConcurrentHashMap<String, Int>()
                    suspend fun runChecks(list: List<Candidate>) = coroutineScope { list.filterNot { isJunkName(it.name) }.map { c ->
                        async {
                            val id = CatalogStore.idOf(c.source, c.entry)
                            val prev = previous[id]
                            // Checked in the last 3 days: carried over without asking the site again.
                            // A name search last checked before the name-match rule is checked again.
                            val predatesRule = c.matchName && prev != null && prev.checked < NAME_MATCH_SINCE
                            if (prev != null && now - prev.checked < 3 * 86_400 && !predatesRule) { fresh[id] = prev; return@async }
                            if (System.currentTimeMillis() > deadline) return@async
                            val outcome = gate.withPermit {
                                // The time budget is judged when a check's turn comes, not when it was queued.
                                // A site that said it's rate-limiting gets a minute's rest before the next check.
                                val rest = pausedUntil - System.currentTimeMillis()
                                if (rest > 0) delay(rest)
                                if (System.currentTimeMillis() > deadline) null
                                else {
                                    delay(site.spacingMs)
                                    check(c, id, site.adapter, blocklist, now, prev).also { o ->
                                        if (o.why?.contains("rate-limiting") == true || o.why?.contains("HTTP 429") == true) pausedUntil = System.currentTimeMillis() + 60_000
                                    }
                                }
                            } ?: return@async
                            synchronized(lock) {
                                if (outcome.feed == null && whyShown < 4) { whyShown++; println("CATALOG $host: ${c.name} didn't pass: ${outcome.why}") }
                                checkedIds += id
                                hostChecked++
                                checked.incrementAndGet()
                                if (outcome.error) { hostErrors++; erroredIds += id; return@async }
                                val feed = outcome.feed ?: return@async
                                // Same first items as a feed already kept here: a duplicate (an alias or a tag
                                // that's always paired with another). Candidates come biggest first, so the
                                // bigger feed is the one kept.
                                val overlap = HashMap<String, Int>()
                                for (k in outcome.keys) feedsByKey[k]?.forEach { overlap[it] = (overlap[it] ?: 0) + 1 }
                                val dup = outcome.keys.size >= 4 && overlap.values.any { it >= (outcome.keys.size * 3 + 3) / 4 }
                                if (dup) return@async
                                for (k in outcome.keys) feedsByKey.getOrPut(k) { mutableListOf() } += id
                                fresh[id] = feed
                                hostPassed++
                                passed.incrementAndGet()
                                outcome.creators.forEach { creatorCounts.merge(it, 1, Int::plus) }
                            }
                        }
                    }.awaitAll() }
                    runChecks(candidates)
                    if (site.discovery is RedgifsDiscovery || site.discovery is TubeIndexDiscovery) {
                        // Second pass: the creators and channels behind the clips in this site's feeds, most
                        // seen first. RedGIFs pages a creator's own clips; a tube site lists what its own
                        // search finds for the channel's name.
                        val tube = site.discovery is TubeIndexDiscovery
                        val known = candidates.mapTo(HashSet()) { it.name.lowercase() }
                        val derived = creatorCounts.entries.sortedByDescending { it.value }.map { it.key }
                            .filter { it.length >= 3 && it.lowercase() !in known && dev.pfeed.domain.filter.HardRules.allowsFeed(site.discovery.source, host, it) }
                            .take(perHostLimit)
                            .map {
                                if (tube) Candidate("tube", host, "$host|$it", it, dev.pfeed.domain.catalog.FeedKind.CHANNEL, 0, drawn = false)
                                else Candidate("redgifs", host, dev.pfeed.source.redgifs.RedgifsAdapter.USER_PREFIX + it, "@$it", dev.pfeed.domain.catalog.FeedKind.PERFORMER, 0, drawn = false)
                            }
                        println("CATALOG $host: ${derived.size} creators or channels found in its feeds")
                        runChecks(derived)
                    }
                    if (site.discovery is TubeIndexDiscovery) {
                        tubeArrive()
                        withTimeoutOrNull((deadline - System.currentTimeMillis()).coerceAtLeast(60_000)) { tubeBarrier.await() }
                        // Skip names this site already has: found in this run, or checked in the last two weeks
                        // (older ones come round again so they stay inside the 30-day window).
                        val recent = now - 14L * 24 * 3600
                        val here = fresh.values.filter { it.host == host }.mapTo(HashSet()) { it.name.lowercase() } +
                            candidates.map { it.name.lowercase() } +
                            previous.values.filter { it.host == host && it.checked >= recent && it.checked >= NAME_MATCH_SINCE }.map { it.name.lowercase() }
                        // Tags, categories and performers from every tube site, this run's and the catalog's:
                        // the terms first (few, and every site has them), then performers by score.
                        val kinds = setOf(dev.pfeed.domain.catalog.FeedKind.TAG.code, dev.pfeed.domain.catalog.FeedKind.CATEGORY.code, dev.pfeed.domain.catalog.FeedKind.PERFORMER.code)
                        val cross = (fresh.values.asSequence() + previous.values.asSequence())
                            .filter { it.source == "tube" && it.host != host && it.kind in kinds }
                            .sortedWith(compareBy<CatalogFeed> { it.kind == dev.pfeed.domain.catalog.FeedKind.PERFORMER.code }.thenByDescending { it.score })
                            .distinctBy { it.name.lowercase() }
                            .filter { it.name.lowercase() !in here }
                            .take(perHostLimit)
                            .map { Candidate("tube", host, "$host|${it.name}", it.name, dev.pfeed.domain.catalog.FeedKind.of(it.kind), 0, drawn = false, matchName = true) }
                            .toList()
                        println("CATALOG $host: ${cross.size} names and terms from the other tube sites")
                        runChecks(cross)
                    }
                    if (hostChecked >= 10 && hostErrors * 10 >= hostChecked * 8) broken += "$host (${hostErrors} of $hostChecked checks failed)"
                    perHostReport[host] = "${candidates.size} found, $hostChecked checked, $hostPassed new or renewed"
                    println("CATALOG $host: ${perHostReport[host]}")
                }
            }.awaitAll()
        }
        }

        if (mode == "partial") {
            val part = Partial(fresh.values.toList(), checkedIds.toList(), erroredIds.toList(), perHostReport.toMap(), broken.toList(), checked.get(), passed.get(), (System.currentTimeMillis() - started) / 60_000)
            java.util.zip.GZIPOutputStream(File(out, "partial.json.gz").outputStream()).use { it.write(json.encodeToString(Partial.serializer(), part).toByteArray()) }
            tmp.deleteRecursively()
            println("CATALOG shard done: ${part.fresh.size} feeds kept, ${part.checked} checked, ${part.passed} passed")
            return@runBlocking
        }

        // Sources CI can't reach (Reddit answers GitHub's network with 429): listed as unchecked, not
        // counted, and checked by the app itself the first time each one loads.
        val unchecked = dev.pfeed.data.settings.SourceCatalog.redditSubs
            .filter { dev.pfeed.domain.filter.HardRules.allowsFeed("reddit", "reddit.com", it) }
            .distinctBy { it.lowercase() }
        // rule34.xxx answers GitHub with 403 but works from phones; it uses Gelbooru's tag names, so
        // Gelbooru's tags that passed here are listed for it too, unchecked.
        val gelbooruPassed = fresh.values.filter { it.host == "gelbooru.com" && it.verified }.sortedByDescending { it.siteCount }
        for (c in gelbooruPassed.take(perHostLimit)) {
            val kind = dev.pfeed.domain.catalog.FeedKind.of(c.kind)
            val tag = c.name.replace(' ', '_')
            val entry = json.encodeToString(dev.pfeed.data.settings.BooruFeed.serializer(), dev.pfeed.data.settings.BooruFeed("rule34.xxx", tag))
            val id = CatalogStore.idOf("booru", entry)
            if (fresh.containsKey(id)) continue
            fresh[id] = CatalogFeed(
                id = id, source = "booru", host = "rule34.xxx", entry = entry, name = c.name, kind = c.kind,
                categories = Taxonomy.label(c.name, kind, drawn = true), items = 0, siteCount = 0, newest = 0,
                checked = now, okStreak = 0, score = 0.25, thumb = null, verified = false,
            )
        }
        // Tube sites that answer GitHub with 403 but work from phones: the tags, categories and
        // performers the other tube sites list, as searches on them, unchecked. The app checks each
        // on its first load, results about the name included (FeedRepository.loadCatalogFeed).
        val tubeKinds = setOf(dev.pfeed.domain.catalog.FeedKind.TAG.code, dev.pfeed.domain.catalog.FeedKind.CATEGORY.code, dev.pfeed.domain.catalog.FeedKind.PERFORMER.code)
        val tubeTerms = fresh.values.asSequence()
            .filter { it.source == "tube" && it.verified && it.kind in tubeKinds }
            .sortedWith(compareBy<CatalogFeed> { it.kind == dev.pfeed.domain.catalog.FeedKind.PERFORMER.code }.thenByDescending { it.score })
            .distinctBy { it.name.lowercase() }
            .take(UNCHECKED_TUBE_TERMS)
            .toList()
        for (host in UNCHECKED_TUBE_HOSTS) for (c in tubeTerms) {
            if (!dev.pfeed.domain.filter.HardRules.allowsFeed("tube", host, c.name)) continue
            val entry = "$host|${c.name}"
            val id = CatalogStore.idOf("tube", entry)
            if (fresh.containsKey(id)) continue
            val kind = dev.pfeed.domain.catalog.FeedKind.of(c.kind)
            fresh[id] = CatalogFeed(
                id = id, source = "tube", host = host, entry = entry, name = c.name, kind = c.kind,
                categories = Taxonomy.label(c.name, kind, drawn = false), items = 0, siteCount = 0, newest = 0,
                checked = now, okStreak = 0, score = 0.2, thumb = null, verified = false,
            )
        }
        for (sub in unchecked) {
            val id = CatalogStore.idOf("reddit", sub)
            if (fresh.containsKey(id)) continue
            fresh[id] = CatalogFeed(
                id = id, source = "reddit", host = "reddit.com", entry = sub, name = "r/$sub", kind = dev.pfeed.domain.catalog.FeedKind.COMMUNITY.code,
                categories = Taxonomy.label(sub, dev.pfeed.domain.catalog.FeedKind.COMMUNITY), items = 0, siteCount = 0, newest = 0,
                checked = now, okStreak = 0, score = 0.2, thumb = null, verified = false,
            )
        }

        // Merge: everything that passed or was carried over, plus previous feeds that weren't judged this
        // run (the site errored, so it may just be down, or the time ran out) while their last good check
        // is within 30 days. A feed the site answered for but that came back empty, stale or a duplicate
        // goes.
        val failed = checkedIds - erroredIds - fresh.keys
        val merged = HashMap<String, CatalogFeed>(fresh)
        for ((id, f) in previous) {
            if (id in merged || id in failed) continue
            if (now - f.checked < 30 * 86_400) merged[id] = f
        }

        val schema = CatalogStore.SCHEMA
        val catalogFile = File(out, "catalog-v$schema.db")
        CatalogStore.write(catalogFile, version, merged.values)
        CatalogStore.gzip(catalogFile, File(out, "catalog-v$schema.db.gz"))
        val delta = CatalogStore.delta(prevVersion, version, previousAll, merged)
        // 7.9 and 7.10 read layout 2 (feeds only, indexes built on the phone); kept for them.
        val v2 = File(out, "catalog-v2.db")
        CatalogStore.write(v2, version, merged.values, schema = 2, light = true)
        CatalogStore.gzip(v2, File(out, "catalog-v2.db.gz"))
        CatalogStore.writeDelta(File(out, "delta-v2.json.gz"), json, delta)

        val working = merged.values.filter { it.verified }
        val perHost = working.groupingBy { it.host }.eachCount().toSortedMap()
        val perTop = HashMap<String, Int>()
        for (f in working) f.categories.mapNotNull { Taxonomy.byId(it)?.parent }.toSet().forEach { perTop[it] = (perTop[it] ?: 0) + 1 }
        val stats = Stats(
            version = version,
            fromVersion = prevVersion,
            feeds = working.size,
            unchecked = merged.size - working.size,
            sources = perHost.size,
            perHost = perHost,
            perTopCategory = perTop.toSortedMap(),
            added = delta.upserts.count { it.id !in previous },
            removed = delta.removes.size,
            checked = checked.get(),
            passed = passed.get(),
            broken = broken.sorted(),
            minutes = maxOf(shardMinutes, (System.currentTimeMillis() - started) / 60_000),
        )
        File(out, "stats.json").writeText(json.encodeToString(Stats.serializer(), stats))
        File(out, "summary.md").writeText(summary(stats, perHostReport, catalogFile, File(out, "catalog-v$schema.db.gz"), File(out, "delta-v2.json.gz")))
        tmp.deleteRecursively()
        println("CATALOG done: ${stats.feeds} feeds from ${stats.sources} sites (${stats.added} added, ${stats.removed} removed) in ${stats.minutes} min")
    }

    /** One health check: the adapter's own first page, with the app's content rules applied. */
    private suspend fun check(c: Candidate, id: String, adapter: CachingAdapter, blocklist: Blocklist, now: Long, prev: CatalogFeed?): Outcome {
        val items: List<MediaItem> = try {
            withTimeoutOrNull(25_000) { adapter.probe(c.entry) } ?: return Outcome(null, emptyList(), error = true, why = "timed out")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            return Outcome(null, emptyList(), error = true, why = e.message ?: e.javaClass.simpleName)
        }
        // Fediverse timelines mix in everyday posts: only media its posters marked sensitive counts.
        val ok = items.filter { blocklist.allows(it) && (c.source != dev.pfeed.source.parse.MastodonParser.SOURCE_ID || it.extras["sensitive"] == "true") }
        if (ok.size < MIN_ITEMS) return Outcome(null, emptyList(), error = false, why = "${items.size} items, ${ok.size} after the content rules")
        if (c.matchName && !NameMatch.about(c.name, ok)) return Outcome(null, emptyList(), error = false, why = "search results aren't about ${c.name}")
        // Real dates only: a date guessed from a post's place in a "newest" list says nothing about age.
        val newest = ok.filter { it.extras[MediaItem.APPROX_DATE] == null }.mapNotNull { it.publishedAt?.epochSecond }.maxOrNull()
        if (newest != null && now - newest > 30 * 86_400) return Outcome(null, emptyList(), error = false, why = "newest item ${(now - newest) / 86_400} days old")
        val streak = (prev?.okStreak ?: 0) + 1
        val feed = CatalogFeed(
            id = id,
            source = c.source,
            host = c.host,
            entry = c.entry,
            name = c.name,
            kind = c.kind.code,
            categories = Taxonomy.label(c.name, c.kind, ok.take(12).map { it.tags }, drawn = c.drawn),
            items = ok.size,
            siteCount = c.siteCount,
            newest = newest ?: 0,
            checked = now,
            okStreak = streak,
            score = score(newest, now, c.siteCount, streak),
            thumb = ok.firstNotNullOfOrNull { it.thumbnailUrl },
        )
        // Fediverse posts reach many servers under different ids: compare them by the original post's address.
        val keys = if (c.source == dev.pfeed.source.parse.MastodonParser.SOURCE_ID) ok.take(8).map { it.pageUrl } else ok.take(8).map { it.key }
        return Outcome(feed, keys, error = false, creators = ok.mapNotNull { it.creator?.trim()?.takeIf { n -> n.isNotEmpty() } }.distinct())
    }

    private fun score(newest: Long?, now: Long, siteCount: Int, streak: Int): Double {
        val ageDays = if (newest == null || newest == 0L) 15.0 else ((now - newest) / 86_400.0).coerceAtLeast(0.0)
        val freshness = exp(-ageDays / 10.0)
        val size = (ln(siteCount.coerceAtLeast(1).toDouble()) / ln(100_000.0)).coerceIn(0.0, 1.0)
        val reliability = (streak / 5.0).coerceAtMost(1.0)
        return (0.45 * freshness + 0.35 * size + 0.20 * reliability).let { Math.round(it * 1000) / 1000.0 }
    }

    private fun summary(s: Stats, perHost: Map<String, String>, db: File, gz: File, delta: File): String = buildString {
        appendLine("## Feed catalog build")
        appendLine()
        appendLine("**${s.feeds} working feeds** from ${s.sources} sites (plus ${s.unchecked} unchecked, which the app checks itself) · ${s.added} added · ${s.removed} removed · ${s.checked} checked this run (${s.passed} passed) · ${s.minutes} min")
        appendLine()
        appendLine("Sizes: catalog ${db.length() / 1024} KB (${gz.length() / 1024} KB gzipped), delta ${delta.length() / 1024} KB gzipped")
        appendLine()
        appendLine("| Site | Feeds | This run |")
        appendLine("|---|---|---|")
        for ((host, n) in s.perHost) appendLine("| $host | $n | ${perHost[host] ?: "carried over"} |")
        appendLine()
        appendLine("| Category | Feeds |")
        appendLine("|---|---|")
        for (top in Taxonomy.tops) appendLine("| ${top.name} | ${s.perTopCategory[top.id] ?: 0} |")
        if (s.broken.isNotEmpty()) {
            appendLine()
            appendLine("Broken this run: " + s.broken.joinToString("; "))
        }
    }

    companion object {
        /** Fewer items than this after the content rules: not a working feed. */
        const val MIN_ITEMS = 3

        /** Words from a site's menus and filler that aren't a subject: never a feed's whole name. */
        private val JUNK_NAMES = setOf(
            "home", "video", "videos", "vid", "vids", "page", "next", "prev", "previous", "login", "log in", "sign up", "signup",
            "search", "all", "new", "newest", "latest", "popular", "top", "top rated", "best", "trending", "random", "more",
            "categories", "category", "tags", "tag", "pornstars", "pornstar", "models", "model", "channels", "channel",
            "porn", "porno", "xxx", "hd", "free", "clip", "clips", "full", "movie", "movies", "watch", "upload", "contact",
        )

        fun isJunkName(name: String): Boolean = name.trim().removePrefix("#").removePrefix("@").lowercase() in JUNK_NAMES

        /** Tube sites GitHub can't reach (HTTP 403) that work from phones: listed unchecked. */
        // YouPorn is also tried as a search site; where those checks pass, the checked feed replaces the
        // unchecked one (same id), and where GitHub is turned away the unchecked one stays.
        val UNCHECKED_TUBE_HOSTS = listOf("youporn.com", "hqporner.com", "sleazyneasy.com")
        /** How many of the other tube sites' terms each of them gets. */
        const val UNCHECKED_TUBE_TERMS = 2000

        /** Name searches checked before this (epoch seconds) predate the name-match rule and are checked again. */
        const val NAME_MATCH_SINCE = 1797544105L
    }
}
