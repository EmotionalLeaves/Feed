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

    /**
     * Words as FTS terms, whole words except the last, which may still be being typed ("big ass" →
     * big ass*): "ass" alone no longer finds "assassin". Null when nothing is left to search.
     */
    fun ftsQuery(q: String): String? {
        val words = q.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.take(6)
        if (words.isEmpty()) return null
        return words.mapIndexed { i, w -> if (i == words.lastIndex) "$w*" else w }.joinToString(" ")
    }

    /**
     * Search results, best answer first: a feed named exactly what you typed, then names that start
     * with it, then names that contain it, then names with all the words; feeds that matched only on
     * a category or the site's name come last. Within each tier the catalog's own order (its score)
     * is kept. [names] are the feeds' names, in catalog order.
     */
    fun nameTier(name: String, query: String): Int {
        val n = dev.pfeed.domain.reco.QueryMatch.tokens(name)
        val q = dev.pfeed.domain.reco.QueryMatch.tokens(query)
        if (q.isEmpty()) return 4
        fun runAt(i: Int) = i + q.size <= n.size && q.indices.all { n[i + it] == q[it] }
        return when {
            n == q -> 0
            runAt(0) -> 1
            n.indices.any { runAt(it) } -> 2
            q.all { it in n } -> 3
            else -> 4
        }
    }

    /** The title for a page tag, or null when it isn't a catalog feed. */
    fun titleOf(tag: String): String? = if (tag.startsWith(PREFIX)) names[tag.removePrefix(PREFIX)] ?: "Feed" else null
}
