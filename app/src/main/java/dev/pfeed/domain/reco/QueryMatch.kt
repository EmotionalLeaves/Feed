package dev.pfeed.domain.reco

import dev.pfeed.domain.model.MediaItem

/**
 * How well an item answers a search, from its own words: title, tags, uploader and credited
 * performers. Whole words only ("ass" doesn't match "class", "anal" doesn't match "canal"), with
 * plurals folded ("blondes" = "blonde") and filler words ("porn", "video", "the") ignored.
 *
 * 2.0  the query as a phrase: the title, a tag or a credited name says exactly it
 * 1.5  every query word is somewhere in the item
 * 1.0  long queries (3+ words): two thirds of the words
 * <1   a few words only: shown only when real matches are scarce
 * 0    nothing in common
 */
object QueryMatch {
    /** A score at or above this is a real match. */
    const val MATCH = 1.0

    /** Words that say nothing about what's wanted ("porn", "video", "the"). */
    val FILLER_WORDS: Set<String> get() = FILLER

    private val FILLER = setOf(
        "a", "an", "the", "and", "or", "of", "in", "on", "with", "for", "to", "by", "at", "from",
        "porn", "porno", "video", "videos", "vid", "vids", "xxx", "hd", "free", "clip", "clips", "full", "movie",
    )

    /** Lowercase words, letters and digits only, plurals folded. */
    fun tokens(text: String?): List<String> {
        if (text.isNullOrBlank()) return emptyList()
        val out = ArrayList<String>()
        val sb = StringBuilder()
        fun flush() { if (sb.isNotEmpty()) { out += fold(sb.toString()); sb.setLength(0) } }
        for (c in text.lowercase()) if (c.isLetterOrDigit()) sb.append(c) else flush()
        flush()
        return out
    }

    private fun fold(w: String): String = when {
        w.length > 4 && w.endsWith("ies") -> w.dropLast(3) + "y"
        w.length > 4 && (w.endsWith("ches") || w.endsWith("shes") || w.endsWith("xes") || w.endsWith("sses")) -> w.dropLast(2)
        w.length > 3 && w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us") -> w.dropLast(1)
        else -> w
    }

    /** The words of [query] that count (filler removed, unless that leaves nothing). */
    fun queryWords(query: String): List<String> {
        val all = tokens(query)
        return all.filter { it !in FILLER }.ifEmpty { all }.distinct()
    }

    /**
     * How well [item] answers [query], through its [dev.pfeed.domain.search.QueryPlan]: each concept
     * of the query counts as found when any of its alternatives is in the item (typed words, slang
     * meanings, a typo's correction), a meaning counting a little less than the word typed.
     */
    fun score(item: MediaItem, query: String): Double {
        val plan = dev.pfeed.domain.search.QueryPlan.of(query)
        if (plan.isEmpty) return 0.0
        val words = plan.concepts.flatMap { tokens(it.typed) }
        val title = tokens(item.title)
        val phrases = ArrayList<List<String>>()
        item.tags.forEach { phrases += tokens(it.replace('_', ' ')) }
        item.creator?.let { phrases += tokens(it) }
        item.extras[Mentions.PERFORMERS]?.split(',')?.forEach { phrases += tokens(it) }
        val qTag = Features.normalizeTag(query.trim().lowercase())
        val normTags = item.tags.map(Features::normalizeTag)

        // Exact: the whole query as typed, as a run of words in the title, or as a whole tag or name.
        val joined = words.joinToString("")
        val exact = when {
            words.isEmpty() -> 0.0
            title == words -> 2.0
            phrases.any { it == words || it.joinToString("") == joined } -> 1.8
            qTag.isNotEmpty() && qTag in normTags -> 1.8
            containsRun(title, words) -> 1.6
            phrases.any { containsRun(it, words) } -> 1.5
            else -> 0.0
        }
        // Concepts: each one found by any alternative, as whole words (or inside a run-together tag).
        val everyWord = HashSet<String>(title)
        phrases.forEach { everyWord += it; if (it.size > 1) everyWord += it.joinToString("") }
        val runTogether = phrases.mapNotNull { p -> p.singleOrNull()?.takeIf { it.length > 5 } }
        fun has(alt: String): Boolean {
            val t = tokens(alt)
            if (t.isEmpty()) return false
            if (t.size == 1) {
                val w = t[0]
                return w in everyWord || (w.length >= 3 && runTogether.any { r -> r.startsWith(w) || r.endsWith(w) })
            }
            return containsRun(title, t) || phrases.any { containsRun(it, t) } || t.joinToString("") in everyWord
        }
        var found = 0.0
        var foundCount = 0
        for (c in plan.concepts) {
            val alts = c.alternatives
            when {
                has(alts[0]) -> { found += 1.0; foundCount++ }
                alts.drop(1).any(::has) -> { found += 0.85; foundCount++ }
            }
        }
        val n = plan.concepts.size
        val byWords = when {
            foundCount == n -> 1.2 + 0.3 * (found / n)
            n >= 3 && foundCount * 3 >= n * 2 -> 1.0
            else -> (foundCount.toDouble() / n) * 0.6
        }
        return maxOf(exact, byWords)
    }

    private fun containsRun(hay: List<String>, run: List<String>): Boolean {
        if (run.isEmpty() || hay.size < run.size) return false
        for (i in 0..hay.size - run.size) if ((run.indices).all { hay[i + it] == run[it] }) return true
        return false
    }
}
