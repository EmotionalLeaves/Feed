package dev.pfeed.catalog

import dev.pfeed.domain.model.MediaItem

/**
 * A site's search for a name returns something for almost any name, often its popular videos.
 * Such a feed counts only when the results are about that name: at least three of the first twelve
 * items, and at least a third of them, name it in the title, tags or uploader.
 */
object NameMatch {
    fun norm(s: String): String = buildString { s.lowercase().forEach { if (it.isLetterOrDigit()) append(it) } }

    /**
     * Whole words: "Ana" is named in "Ana gets wet" but not in "banana" or "anal". A long name also
     * counts run together ("lenapaul", a tag style some sites use).
     */
    fun mentions(name: String, item: MediaItem): Boolean {
        val q = dev.pfeed.domain.reco.QueryMatch.tokens(name)
        if (q.isEmpty() || q.joinToString("").length < 3) return false
        val joined = q.joinToString("")
        val fields = listOfNotNull(item.title, item.creator).plus(item.tags.map { it.replace('_', ' ').replace('-', ' ') })
        return fields.any { f ->
            val t = dev.pfeed.domain.reco.QueryMatch.tokens(f)
            (t.size >= q.size && (0..t.size - q.size).any { i -> q.indices.all { t[i + it] == q[it] } }) ||
                (joined.length >= 6 && t.any { it == joined })
        }
    }

    fun about(name: String, items: List<MediaItem>): Boolean {
        val first = items.take(12)
        val hits = first.count { mentions(name, it) }
        return hits >= 3 && hits * 3 >= first.size
    }
}
