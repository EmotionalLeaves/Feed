package dev.pfeed.domain.search

import dev.pfeed.domain.reco.QueryMatch

/**
 * A search, understood: the query split into concepts, each with the words that can stand for it.
 *
 * 1. Normalize: lowercase, emoji to words, punctuation out, filler words ("porn", "video") out.
 * 2. Dictionary: the longest known term at each point ("big tits", "two girls", "joi") brings its
 *    meanings along (see [SearchDictionary]).
 * 3. Typos: a word the dictionary doesn't know is matched to the closest word it does (a small edit
 *    distance), and to the closest word in the catalog when the caller passes one in.
 *
 * Concepts are ANDed by whoever uses the plan (all of them should be present, each by any of its
 * alternatives); [relaxed] drops the weakest so a search always has something to show.
 */
data class QueryPlan(val query: String, val concepts: List<Concept>) {

    /** One part of the query: what was typed and every phrase that can stand for it, typed first. */
    data class Concept(val typed: String, val alternatives: List<String>, val corrected: Boolean = false) {
        /** A concept the dictionary expanded or a typo correction: more alternatives, less certain. */
        val expanded: Boolean get() = alternatives.size > 1
    }

    val isEmpty: Boolean get() = concepts.isEmpty()

    /**
     * What to send to the sites: the words as typed, except emoji (their first meaning) and typos
     * (their correction), since a site's own search doesn't know either.
     */
    val siteQuery: String get() = concepts.joinToString(" ") { c ->
        when {
            c.typed.none(Char::isLetterOrDigit) -> c.alternatives.firstOrNull { a -> a.any(Char::isLetterOrDigit) } ?: c.typed
            c.corrected -> c.alternatives.getOrElse(1) { c.typed }
            else -> c.typed
        }
    }.trim()

    /**
     * The same search in the words sites and tags use most ("two girls on a couch" → "lesbian
     * couch"): each expanded concept by its first meaning. Null when that's no different.
     */
    val expandedQuery: String? get() {
        val q = concepts.joinToString(" ") { c -> c.alternatives.drop(1).firstOrNull { a -> a.any(Char::isLetterOrDigit) } ?: c.typed }.trim()
        return q.takeIf { it.isNotEmpty() && it != siteQuery }
    }

    /** The plan with its least specific concept dropped (the one with the most alternatives, then the last). */
    fun relaxed(): QueryPlan? {
        if (concepts.size <= 1) return null
        val drop = concepts.withIndex().maxWith(compareBy({ it.value.alternatives.size }, { it.index })).index
        return copy(concepts = concepts.filterIndexed { i, _ -> i != drop })
    }

    companion object {
        private const val MAX_ALTERNATIVES = 8
        private val cache = object : LinkedHashMap<String, QueryPlan>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, QueryPlan>?) = size > 200
        }

        /** Lowercase, emoji replaced by their words, anything but letters, digits and spaces removed. */
        fun clean(text: String): String {
            val sb = StringBuilder()
            var i = 0
            val lower = text.lowercase()
            while (i < lower.length) {
                val cp = lower.codePointAt(i)
                val n = Character.charCount(cp)
                val ch = lower.substring(i, i + n)
                when {
                    Character.isLetterOrDigit(cp) -> sb.append(ch)
                    // Emoji stand alone as words ("🍑" is in the dictionary).
                    Character.getType(cp) == Character.OTHER_SYMBOL.toInt() -> sb.append(' ').append(ch).append(' ')
                    else -> sb.append(' ')
                }
                i += n
            }
            return sb.toString().trim().replace(Regex("\\s+"), " ")
        }

        /** The plan for [query]; [vocabulary] adds words to correct typos against (e.g. catalog terms). */
        fun of(query: String, vocabulary: (String) -> String? = { null }): QueryPlan {
            synchronized(cache) { cache[query]?.let { return it } }
            val plan = build(query, vocabulary)
            synchronized(cache) { cache[query] = plan }
            return plan
        }

        private fun build(query: String, vocabulary: (String) -> String?): QueryPlan {
            val all = clean(query).split(' ').filter { it.isNotEmpty() }
            val words = all.filter { it !in QueryMatch.FILLER_WORDS }.ifEmpty { all }
            val concepts = ArrayList<Concept>()
            var i = 0
            while (i < words.size) {
                // The longest dictionary term starting here.
                var matched = false
                for (len in minOf(SearchDictionary.longestTerm, words.size - i) downTo 1) {
                    val term = words.subList(i, i + len).joinToString(" ")
                    val meanings = SearchDictionary.meanings(term)
                    if (meanings.isNotEmpty()) {
                        concepts += Concept(term, (listOf(term) + meanings + secondHop(meanings)).distinct().take(MAX_ALTERNATIVES))
                        i += len
                        matched = true
                        break
                    }
                }
                if (matched) continue
                val w = words[i]
                // A word the dictionary doesn't know: the closest one it does, or the closest catalog word.
                val fix = if (w.length >= 4 && w !in SearchDictionary.words && w.toIntOrNull() == null) {
                    closest(w, SearchDictionary.entries.keys.filter { ' ' !in it }) ?: closest(w, SearchDictionary.words) ?: vocabulary(w)
                } else null
                concepts += if (fix != null && fix != w) {
                    Concept(w, (listOf(w, fix) + SearchDictionary.meanings(fix)).distinct().take(MAX_ALTERNATIVES), corrected = true)
                } else {
                    Concept(w, listOf(w))
                }
                i++
            }
            return QueryPlan(query, concepts.distinctBy { it.typed })
        }

        /** Meanings of meanings, one step only (so "pawg" also finds what "big ass" finds). */
        private fun secondHop(meanings: List<String>): List<String> =
            meanings.take(2).flatMap { SearchDictionary.meanings(it).take(2) }

        /**
         * The closest word to [w] in [candidates], within one edit for short words and two for long
         * ones (insert, delete, change, or swap two neighbours); null when nothing is that close.
         */
        fun closest(w: String, candidates: Collection<String>): String? {
            // One edit for words up to seven letters, two beyond: "lesbain" finds "lesbian", but a
            // real word in another language ("grandes") isn't bent into "grandma".
            val limit = if (w.length <= 7) 1 else 2
            var best: String? = null
            var bestD = limit + 1
            for (c in candidates) {
                if (kotlin.math.abs(c.length - w.length) > limit) continue
                if (c.isEmpty() || c[0] != w[0] && (w.length < 2 || c.length < 2 || c[0] != w[1])) continue
                val d = distance(w, c, limit)
                if (d < bestD) { bestD = d; best = c; if (d == 1) { /* keep looking for 0 is impossible here */ } }
            }
            return best
        }

        /** Damerau–Levenshtein distance (optimal string alignment), stopping early past [limit]. */
        fun distance(a: String, b: String, limit: Int = Int.MAX_VALUE): Int {
            val n = a.length
            val m = b.length
            var prev2 = IntArray(m + 1)
            var prev = IntArray(m + 1) { it }
            var cur = IntArray(m + 1)
            for (i in 1..n) {
                cur[0] = i
                var rowMin = cur[0]
                for (j in 1..m) {
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    var v = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
                    if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) v = minOf(v, prev2[j - 2] + 1)
                    cur[j] = v
                    if (v < rowMin) rowMin = v
                }
                if (rowMin > limit) return limit + 1
                val t = prev2; prev2 = prev; prev = cur; cur = t
            }
            return prev[m]
        }
    }
}
