package dev.pfeed.domain.catalog

/** Opening a single catalog feed as a page: its route tag, and the names of feeds opened so far. */
object CatalogFeeds {
    /** A page tag "~feed:<id>" opens that catalog feed on its own. */
    const val PREFIX = "~feed:"

    private val names = java.util.concurrent.ConcurrentHashMap<String, String>()

    fun tag(id: String, name: String): String {
        names[id] = name
        return PREFIX + id
    }

    /** Words as FTS prefix terms ("big ass" → big* ass*); null when nothing is left to search. */
    fun ftsQuery(q: String): String? = q.lowercase()
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter { it.isNotEmpty() }
        .take(6)
        .joinToString(" ") { "$it*" }
        .ifBlank { null }

    /** The title for a page tag, or null when it isn't a catalog feed. */
    fun titleOf(tag: String): String? = if (tag.startsWith(PREFIX)) names[tag.removePrefix(PREFIX)] ?: "Feed" else null
}
