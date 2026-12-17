package dev.pfeed.data.catalog

import dev.pfeed.data.repo.SignalRepository
import dev.pfeed.source.CatalogEntrySource
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Picks, per source, which catalog feeds For You draws from: the ones you follow, then for each of
 * your strongest interests the best feeds that match it, then the best-scored rest. Re-picked at most
 * every [TTL_MS] (and whenever the catalog or your choices change), so a session's feed list stays put.
 */
@Singleton
class CatalogSelector @Inject constructor(
    private val catalog: CatalogRepository,
    private val signals: SignalRepository,
) : CatalogEntrySource {

    private data class Pick(val at: Long, val generation: Int, val skip: Set<String>, val entries: List<String>)

    private val picks = java.util.concurrent.ConcurrentHashMap<String, Pick>()

    override suspend fun entriesFor(sourceId: String, skipGroups: Set<String>): List<String> {
        val gen = catalog.generation.value
        val now = System.currentTimeMillis()
        picks[sourceId]?.let { p -> if (p.generation == gen && p.skip == skipGroups && now - p.at < TTL_MS) return p.entries }
        val entries = runCatching { pick(sourceId, skipGroups) }.getOrDefault(emptyList())
        picks[sourceId] = Pick(now, gen, skipGroups, entries)
        return entries
    }

    private suspend fun pick(sourceId: String, skip: Set<String>): List<String> {
        val dao = catalog.dao()
        if (dao.count() == 0) return emptyList()
        val skipList = skip.toList().ifEmpty { listOf("") }
        val out = LinkedHashSet<String>()
        // What you follow, from this source.
        dao.followedOf(sourceId).filter { it.host !in skip }.forEach { out += it.entry }
        // Your interests: the best few matching feeds for each.
        val tags = runCatching { signals.affinities().tags }.getOrNull().orEmpty()
        val interests = tags.entries.filter { it.value > 0 }.sortedByDescending { it.value }.take(MAX_INTERESTS).map { it.key }
        for (tag in interests) {
            val match = dev.pfeed.domain.catalog.CatalogFeeds.ftsQuery(tag.removePrefix("w:").replace('_', ' ')) ?: continue
            dao.matchingOf(sourceId, match, skipList, PER_INTEREST).forEach { out += it }
            if (out.size >= LIMIT) break
        }
        // The best of the rest.
        if (out.size < LIMIT) dao.bestOf(sourceId, skipList, LIMIT).forEach { out += it.entry }
        return out.take(LIMIT)
    }

    companion object {
        private const val TTL_MS = 60 * 60_000L
        private const val LIMIT = 400
        private const val MAX_INTERESTS = 12
        private const val PER_INTEREST = 12
    }
}
