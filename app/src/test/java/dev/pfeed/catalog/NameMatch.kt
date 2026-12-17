package dev.pfeed.catalog

import dev.pfeed.domain.model.MediaItem

/**
 * A site's search for a name returns something for almost any name, often its popular videos.
 * Such a feed counts only when the results are about that name: at least three of the first twelve
 * items, and at least a third of them, name it in the title, tags or uploader.
 */
object NameMatch {
    fun norm(s: String): String = buildString { s.lowercase().forEach { if (it.isLetterOrDigit()) append(it) } }

    fun mentions(name: String, item: MediaItem): Boolean {
        val n = norm(name)
        if (n.length < 3) return false
        val text = norm(listOfNotNull(item.title, item.creator).plus(item.tags).joinToString(" "))
        return n in text
    }

    fun about(name: String, items: List<MediaItem>): Boolean {
        val first = items.take(12)
        val hits = first.count { mentions(name, it) }
        return hits >= 3 && hits * 3 >= first.size
    }
}
