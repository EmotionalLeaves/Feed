package dev.pfeed.source

/**
 * Feeds from the catalog that a source should draw from in For You, beside its own configured
 * entries: what you follow first, then the catalog feeds that best match your tastes, then the
 * best-scored ones. Hidden and muted feeds (and hidden or muted sources) never come back from it.
 */
interface CatalogEntrySource {
    /** Entries (in the adapter's own format) for [sourceId], leaving out feeds on [skipGroups] (resting sites). */
    suspend fun entriesFor(sourceId: String, skipGroups: Set<String>): List<String>

    companion object {
        val NONE = object : CatalogEntrySource {
            override suspend fun entriesFor(sourceId: String, skipGroups: Set<String>) = emptyList<String>()
        }
    }
}
