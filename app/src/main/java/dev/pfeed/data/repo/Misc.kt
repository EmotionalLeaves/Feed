package dev.pfeed.data.repo

import android.content.Context
import android.net.ConnectivityManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.pfeed.domain.model.MediaItem
import java.util.UUID
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** Hands a fixed list (search results, a library tab) to the viewer screen without serialising it into a route. */
@Singleton
class TransientFeedHolder @Inject constructor(
    private val kv: dev.pfeed.data.db.KvDao,
    private val json: kotlinx.serialization.json.Json,
    @dev.pfeed.di.ApplicationScope private val scope: kotlinx.coroutines.CoroutineScope,
) {
    @kotlinx.serialization.Serializable
    private data class Saved(val items: List<MediaItem>, val start: Int, val continueWith: String? = null, val title: String? = null)

    private val lists = LinkedHashMap<String, Saved>()

    /**
     * [continueWith]: a search to keep going with once the list runs out (search results play on
     * as an endless feed of the same query instead of stopping at the last result).
     *
     * The list is also written to the encrypted database, so a viewer screen that Android rebuilds
     * after killing the app in the background (see [restore]) still has its posts.
     */
    fun put(items: List<MediaItem>, start: Int, continueWith: String? = null, title: String? = null): String {
        val token = UUID.randomUUID().toString()
        val saved = Saved(items.take(MAX_ITEMS), start.coerceIn(0, (minOf(items.size, MAX_ITEMS) - 1).coerceAtLeast(0)), continueWith, title)
        synchronized(this) {
            lists[token] = saved
            while (lists.size > KEEP) lists.remove(lists.keys.first())
        }
        scope.launch {
            runCatching {
                val now = System.currentTimeMillis()
                kv.upsert(dev.pfeed.data.db.KvEntity(PREFIX + token, json.encodeToString(Saved.serializer(), saved), now))
                kv.keysWithPrefix(PREFIX).dropLast(KEEP).forEach { kv.delete(it) }
            }
        }
        return token
    }

    /** What the list is ("Saved", a search), shown at the top of the viewer. */
    @Synchronized
    fun title(token: String): String? = lists[token]?.title

    @Synchronized
    fun get(token: String): Pair<List<MediaItem>, Int>? = lists[token]?.let { it.items to it.start }

    @Synchronized
    fun continuation(token: String): String? = lists[token]?.continueWith

    /** Loads a list kept from before the app was killed back into memory. @return whether it was there. */
    suspend fun restore(token: String): Boolean {
        if (synchronized(this) { token in lists }) return true
        val row = runCatching { kv.get(PREFIX + token) }.getOrNull() ?: return false
        val saved = runCatching { json.decodeFromString(Saved.serializer(), row.value) }.getOrNull() ?: return false
        synchronized(this) { lists[token] = saved }
        return true
    }

    private companion object {
        const val PREFIX = "viewer:"
        const val KEEP = 8
        /** A viewer list is a screenful of search results or a library tab; this caps a huge one. */
        const val MAX_ITEMS = 400
    }
}

@Singleton
class NetworkMonitor @Inject constructor(@ApplicationContext context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    val isMetered: Boolean get() = cm?.isActiveNetworkMetered ?: false

    private val _online = kotlinx.coroutines.flow.MutableStateFlow(true)

    /** Whether the phone has a working internet connection right now (for the quiet "Offline" mark). */
    val online: kotlinx.coroutines.flow.StateFlow<Boolean> = _online

    init {
        runCatching {
            _online.value = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
                ?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            cm?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: android.net.Network, caps: android.net.NetworkCapabilities) {
                    _online.value = caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
                override fun onLost(network: android.net.Network) { _online.value = false }
            })
        }
    }
}
