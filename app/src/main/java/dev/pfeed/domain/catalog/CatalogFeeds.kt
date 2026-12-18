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
     * alternatives ("big tits" OR busty …). Words match whole (with their plural: "blonde" also finds
     * "blondes"), so "joi" doesn't find "joints"; only the last word typed, when it isn't a known
     * term, matches as a prefix, since it may still be being typed. Null when nothing is left.
     */
    fun ftsQuery(q: String): String? {
        val plan = QueryPlan.of(q)
        return if (plan.isEmpty) null else fts(plan.concepts, plan.concepts.last(), namesOnly = false)
    }

    /** One FTS query to try; [interleave] stages are read side by side (a slice of each per page). */
    data class Stage(val sql: String, val interleave: Boolean)

    /**
     * The FTS queries to try in turn until a page is full: every concept together; for three or more
     * concepts, all but the least specific; then each concept on its own, read side by side so every
     * part of the search shows up. A search finds something whenever any of its words is in the catalog.
     */
    fun ftsStages(q: String): List<Stage> {
        val plan = QueryPlan.of(q)
        if (plan.isEmpty) return emptyList()
        val last = plan.concepts.last()
        val out = ArrayList<Stage>()
        fun add(concepts: List<QueryPlan.Concept>, interleave: Boolean, namesOnly: Boolean) {
            fts(concepts, last, namesOnly)?.let { sql -> if (out.none { it.sql == sql }) out += Stage(sql, interleave) }
        }
        // Feed names first (a feed named for it is the best answer), then names, sites and categories.
        for (namesOnly in listOf(true, false)) add(plan.concepts, interleave = false, namesOnly = namesOnly)
        if (plan.concepts.size >= 3) plan.relaxed()?.let { r -> for (namesOnly in listOf(true, false)) add(r.concepts, interleave = false, namesOnly = namesOnly) }
        if (plan.concepts.size > 1) plan.concepts.forEach { add(listOf(it), interleave = true, namesOnly = true) }
        return out
    }

    /**
     * Whether this phone's SQLite reads FTS queries with the "enhanced" syntax (parentheses; AND
     * binds tighter than OR). Then each group of alternatives needs parentheses, or "a OR b c" would
     * mean "a OR (b AND c)". In the standard syntax OR already binds tighter, and parentheses aren't
     * understood. Set at app start and when the catalog opens (PRAGMA compile_options).
     */
    @Volatile var parenthesized: Boolean = false

    private fun fts(concepts: List<QueryPlan.Concept>, lastTyped: QueryPlan.Concept?, namesOnly: Boolean): String? {
        val col = if (namesOnly) "name:" else ""
        val groups = concepts.mapNotNull { c ->
            val stillTyping = c === lastTyped && !c.expanded
            val alts = c.alternatives.flatMap { terms(it, prefix = stillTyping && it == c.typed) }.distinct().mapNotNull { t ->
                when {
                    !namesOnly -> t
                    // A column-qualified phrase finds nothing in this FTS setup: adjacent words instead.
                    // Not for a phrase that repeats a word ("girl on girl"): one word would count twice
                    // and "girl on top" would match.
                    t.startsWith("\"") -> t.trim('"').split(' ').let { w -> if (w.toSet().size < w.size) null else w.joinToString(" NEAR/0 ") { "name:$it" } }
                    else -> col + t
                }
            }
            when {
                alts.isEmpty() -> null
                alts.size == 1 -> alts[0]
                parenthesized && concepts.size > 1 -> "(" + alts.joinToString(" OR ") + ")"
                else -> alts.joinToString(" OR ")
            }
        }
        return groups.takeIf { it.isNotEmpty() }?.joinToString(" ")
    }

    /** One alternative as FTS terms: a quoted phrase; a prefix; or a whole word and its plural. */
    private fun terms(alt: String, prefix: Boolean): List<String> {
        val words = alt.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        if (words.size > 1) return listOf("\"" + words.joinToString(" ") + "\"")
        val w = words[0]
        return when {
            prefix -> listOf("$w*")
            w.length >= 3 && !w.endsWith("s") && w.any { it.isLetter() } -> listOf(w, w + "s")
            else -> listOf(w)
        }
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
