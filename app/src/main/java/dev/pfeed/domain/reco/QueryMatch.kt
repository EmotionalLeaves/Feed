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

    fun score(item: MediaItem, query: String): Double {
        val words = queryWords(query)
        if (words.isEmpty()) return 0.0
        val title = tokens(item.title)
        val phrases = ArrayList<List<String>>()
        item.tags.forEach { phrases += tokens(it.replace('_', ' ')) }
        item.creator?.let { phrases += tokens(it) }
        item.extras[Mentions.PERFORMERS]?.split(',')?.forEach { phrases += tokens(it) }
        val qTag = Features.normalizeTag(query.trim().lowercase())
        val normTags = item.tags.map(Features::normalizeTag)

        // Exact: the whole query as a run of words in the title, or as a whole tag or name.
        val joined = words.joinToString("")
        val exact = when {
            title == words -> 2.0
            phrases.any { it == words || it.joinToString("") == joined } -> 1.8
            qTag.isNotEmpty() && qTag in normTags -> 1.8
            containsRun(title, words) -> 1.6
            phrases.any { containsRun(it, words) } -> 1.5
            else -> 0.0
        }
        // Coverage: each word anywhere, as a whole word (or inside a run-together tag, "bigtits").
        val everyWord = HashSet<String>(title)
        phrases.forEach { everyWord += it; if (it.size > 1) everyWord += it.joinToString("") }
        val runTogether = phrases.mapNotNull { p -> p.singleOrNull()?.takeIf { it.length > 5 } }
        val found = words.count { w -> w in everyWord || (w.length >= 3 && runTogether.any { r -> r.startsWith(w) || r.endsWith(w) }) }
        val cover = found / words.size.toDouble()
        val byWords = when {
            found == words.size -> 1.5
            words.size >= 3 && cover >= 2.0 / 3 -> 1.0
            else -> cover * 0.6
        }
        return maxOf(exact, byWords)
    }

    private fun containsRun(hay: List<String>, run: List<String>): Boolean {
        if (run.isEmpty() || hay.size < run.size) return false
        for (i in 0..hay.size - run.size) if ((run.indices).all { hay[i + it] == run[it] }) return true
        return false
    }
}
