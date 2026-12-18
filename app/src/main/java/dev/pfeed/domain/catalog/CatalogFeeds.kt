package dev.pfeed.domain.catalog

import dev.pfeed.domain.search.QueryPlan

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
     * The search as an FTS query: every concept of its [QueryPlan] must be there, each by any of its
     * alternatives ("big tits" OR busty …). Single words of four letters or more match as prefixes
     * ("blonde" finds "blondes"), shorter ones whole ("ass" doesn't find "assassin"); the last word
     * typed always matches as a prefix, since it may still be being typed. Null when nothing is left.
     */
    fun ftsQuery(q: String): String? = ftsStages(q).firstOrNull()

    /**
     * The FTS queries to try in turn until a page is full: every concept, then with the least
     * specific concepts dropped one by one, then any concept at all. A search always finds something
     * when any of its words is in the catalog.
     */
    fun ftsStages(q: String): List<String> {
        val plan = QueryPlan.of(q)
        if (plan.isEmpty) return emptyList()
        val out = ArrayList<String>()
        var p: QueryPlan? = plan
        while (p != null) {
            fts(p.concepts, plan.concepts.lastOrNull())?.let { if (it !in out) out += it }
            p = p.relaxed()
        }
        if (plan.concepts.size > 1) {
            val any = plan.concepts.flatMap { c -> c.alternatives.mapNotNull { term(it, last = c === plan.concepts.last() && it == c.typed) } }.distinct()
            if (any.isNotEmpty()) any.joinToString(" OR ").let { if (it !in out) out += it }
        }
        return out
    }

    /**
     * Whether this phone's SQLite reads FTS queries with the "enhanced" syntax (parentheses; AND
     * binds tighter than OR). Then each group of alternatives needs parentheses, or "a OR b c" would
     * mean "a OR (b AND c)". In the standard syntax OR already binds tighter, and parentheses aren't
     * understood. Set by CatalogRepository when it opens the catalog (PRAGMA compile_options).
     */
    @Volatile var parenthesized: Boolean = false

    private fun fts(concepts: List<QueryPlan.Concept>, lastTyped: QueryPlan.Concept?): String? {
        val groups = concepts.mapNotNull { c ->
            val alts = c.alternatives.mapNotNull { term(it, last = c === lastTyped && it == c.typed) }.distinct()
            when {
                alts.isEmpty() -> null
                alts.size == 1 -> alts[0]
                parenthesized && concepts.size > 1 -> "(" + alts.joinToString(" OR ") + ")"
                else -> alts.joinToString(" OR ")
            }
        }
        return groups.takeIf { it.isNotEmpty() }?.joinToString(" ")
    }

    /** One alternative as an FTS term: a quoted phrase, a prefix, or a whole word. */
    private fun term(alt: String, last: Boolean): String? {
        val words = alt.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return null
        if (words.size > 1) return "\"" + words.joinToString(" ") + "\""
        val w = words[0]
        return if (last || w.length >= 4) "$w*" else w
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
