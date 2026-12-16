package dev.pfeed.data.repo

import dev.pfeed.data.db.KvDao
import dev.pfeed.data.db.KvEntity
import dev.pfeed.domain.model.FeedMode
import dev.pfeed.domain.model.MediaItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Where you were in the main feed: the posts around the one on screen and which one it was. Read
 * back only when Android rebuilds the feed after killing the app in the background, so you land on
 * the same post instead of a freshly ranked feed. A normal launch starts fresh as before.
 */
@Singleton
class FeedPosition @Inject constructor(
    private val kv: KvDao,
    private val json: Json,
) {
    @Serializable
    data class Window(val mode: String, val items: List<MediaItem>, val index: Int, val at: Long)

    suspend fun save(mode: FeedMode, list: List<MediaItem>, index: Int, now: Long = System.currentTimeMillis()) {
        val window = window(mode, list, index, now) ?: return
        runCatching { kv.upsert(KvEntity(ROW, json.encodeToString(Window.serializer(), window), now)) }
    }

    suspend fun read(now: Long = System.currentTimeMillis()): Window? {
        val row = runCatching { kv.get(ROW) }.getOrNull() ?: return null
        val w = runCatching { json.decodeFromString(Window.serializer(), row.value) }.getOrNull() ?: return null
        return w.takeIf { now - it.at in 0..MAX_AGE_MS && it.items.isNotEmpty() && it.index in it.items.indices }
    }

    suspend fun clear() { runCatching { kv.delete(ROW) } }

    companion object {
        private const val ROW = "feed_position"
        /** Links in older windows may have expired: start fresh instead. */
        const val MAX_AGE_MS = 6 * 60 * 60_000L
        const val BEHIND = 3
        const val AHEAD = 40

        /** The posts kept: a few behind the current one (to swipe back to) and a good run ahead. */
        internal fun window(mode: FeedMode, list: List<MediaItem>, index: Int, now: Long): Window? {
            val current = list.getOrNull(index) ?: return null
            if (!PoolCache.keepable(current)) return null
            val slice = list.subList((index - BEHIND).coerceAtLeast(0), (index + AHEAD + 1).coerceAtMost(list.size)).filter(PoolCache::keepable)
            val at = slice.indexOfFirst { it.key == current.key }
            return if (at < 0) null else Window(mode.name, slice, at, now)
        }
    }
}
