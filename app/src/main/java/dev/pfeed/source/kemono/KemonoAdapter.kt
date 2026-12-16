package dev.pfeed.source.kemono

import dev.pfeed.source.parse.scan

import dev.pfeed.source.net.attempt
import dev.pfeed.data.settings.DefaultSources
import dev.pfeed.data.settings.SettingsRepository
import dev.pfeed.domain.model.AuthContext
import dev.pfeed.domain.model.AuthResult
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import dev.pfeed.domain.model.Page
import dev.pfeed.source.net.CachingAdapter
import dev.pfeed.source.net.HttpJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * coomer.su (OnlyFans / Fansly) and kemono.su (Patreon / Fanbox / Fantia / Gumroad) — two large
 * creator-leak aggregators that share one open JSON API. Both expose a site-wide recent-posts feed
 * at `/api/v1/posts?o={offset}` (50 per page), which is exactly a scrollable feed: paging the offset
 * walks backwards through everything posted, so the stream is effectively endless.
 *
 * Each post can carry a main file plus extra attachments; every image/video among them becomes its
 * own feed item. Files live at `https://{host}/data{path}`, thumbnails at
 * `https://img.{host}/thumbnail/data{path}` (images only).
 *
 * These have no booru-style tags; the creator and service (onlyfans/patreon/…) are used as tags so
 * the recommender can still learn ("more from this creator / this platform").
 */
@Singleton
class KemonoAdapter @Inject constructor(
    private val settings: SettingsRepository,
    private val http: HttpJson,
) : CachingAdapter() {
    override val id = SOURCE_ID
    override val displayName = "Coomer / Kemono"
    override val requiresAuth = false
    override val maxConcurrency = 3
    override val entriesPerExtend = 4
    // The posts API answers with large JSON pages and can be slow; plus the file-server check.
    override val entryTimeoutMs = 25_000L

    override suspend fun authenticate(ctx: AuthContext) = AuthResult.NotRequired

    override suspend fun entries(): List<String> =
        settings.get().kemonoHosts.map(::canonicalHost).filterNot { DefaultSources.isSfwOnlyHost(it) }.distinct()

    /** Token = offset into the site-wide recent-posts list, in steps of [PAGE]. */
    override suspend fun fetchEntryPage(entry: String, token: String?): EntryPage {
        val host = canonicalHost(entry)
        if (host.isEmpty()) return EntryPage(emptyList(), null)
        val offset = token?.toIntOrNull() ?: 0
        val root = api("https://$host/api/v1/posts?o=$offset")
        val posts = postsArray(root)
        val items = playable(host, posts.flatMap { post -> itemsFromPost(host, post) })
        // Stop when the API returns an empty page; otherwise step one page deeper.
        val next = if (posts.isEmpty() || offset >= MAX_OFFSET) null else (offset + PAGE).toString()
        return EntryPage(items, next)
    }

    override suspend fun search(query: String, cursor: String?): Page<MediaItem> = cachedSearch(query, cursor) {
        val q = query.trim()
        if (q.isEmpty()) return@cachedSearch emptyList()
        val hosts = entries()
        val remote = hosts.flatMap { host ->
            attempt {
                val root = api("https://$host/api/v1/posts?q=${URLEncoder.encode(q, "UTF-8")}&o=0")
                // Same check as the feed: don't return results whose files can't load right now.
                playable(host, postsArray(root).flatMap { itemsFromPost(host, it) })
            }.getOrDefault(emptyList())
        }
        (remote + poolMatches(query)).distinctBy { it.key }
    }

    private val filesOk = java.util.concurrent.ConcurrentHashMap<String, Pair<Long, Boolean>>()

    /**
     * The post list and the files live on different servers, and the file servers have long outages
     * while the list keeps answering. Handing out posts whose files can't load just fills the feed
     * with spinners, so check one file (first byte only) every few minutes and report the outage
     * as what it is instead.
     */
    /**
     * [items] as they can be shown right now. When the file servers answer, as they are. When they
     * don't (they're often down, and unreachable from some networks: checked from CI, where the
     * nN.coomer.st servers time out while img.coomer.st answers), the pictures are still shown from
     * the thumbnail server (up to 800 px), with the original kept for when it comes back. Only if
     * nothing is left is the outage reported.
     */
    private suspend fun playable(host: String, items: List<MediaItem>): List<MediaItem> {
        if (filesReachable(host, items)) return items
        return thumbnailFallback(items).ifEmpty {
            throw dev.pfeed.source.SourceException(id, "$host lists posts, but its file servers aren't responding (an outage on their side). Retrying every few minutes.")
        }
    }

    private suspend fun filesReachable(host: String, items: List<MediaItem>): Boolean {
        // Two files from different posts (plus a thumbnail): one deleted upload isn't an outage.
        val samples = (items.filter { it.type == MediaType.IMAGE } + items).mapNotNull { it.extras["media"] }.distinct().take(3)
        if (samples.isEmpty()) return true
        val now = System.currentTimeMillis()
        val cached = filesOk[host]?.takeIf { now - it.first < FILE_CHECK_EVERY_MS }
        // All samples at once, first success wins: checking them one after another could take
        // longer than the whole request is allowed (seen on CI: "Timed out" with servers fine).
        val ok = cached?.second ?: (kotlinx.coroutines.withTimeoutOrNull(FILE_CHECK_TIMEOUT_MS) {
            kotlinx.coroutines.channels.Channel<Boolean>(samples.size).let { ch ->
                kotlinx.coroutines.coroutineScope {
                    val jobs = samples.map { url -> launch { ch.send(attempt { http.reachable(url) }.getOrDefault(false)) } }
                    var any = false
                    repeat(samples.size) { if (!any && ch.receive()) any = true }
                    jobs.forEach { it.cancel() }
                    any
                }
            }
        } ?: false).also { filesOk[host] = now to it }
        return ok
    }

    /**
     * The API answers JSON only when asked with `Accept: text/css` (an anti-scraping quirk since 2025);
     * fall back to a plain request in case that ever changes back.
     */
    private suspend fun api(url: String): kotlinx.serialization.json.JsonElement =
        try {
            http.get(id, url, mapOf("Accept" to "text/css"))
        } catch (e: dev.pfeed.source.SourceException) {
            attempt { http.get(id, url) }.getOrElse { throw e }
        }

    private fun postsArray(root: kotlinx.serialization.json.JsonElement): List<JsonObject> = when {
        root is JsonArray -> root.mapNotNull { it as? JsonObject }
        root is JsonObject && root["posts"] is JsonArray -> (root["posts"] as JsonArray).mapNotNull { it as? JsonObject }
        else -> emptyList()
    }



    companion object {
        const val SOURCE_ID = "kemono"

        private val DATA = Regex("""^https://([^/]+)/data/""")

        /** https://{host}/data/… → https://img.{host}/thumbnail/data/… */
        internal fun thumbnailOf(url: String): String? =
            DATA.find(url)?.let { m -> url.replaceRange(m.range, "https://img.${m.groupValues[1]}/thumbnail/data/") }

        /** Pictures only (videos have no thumbnail), served from the thumbnail server. */
        internal fun thumbnailFallback(items: List<MediaItem>): List<MediaItem> = items.mapNotNull { item ->
            if (item.type != MediaType.IMAGE) return@mapNotNull null
            val original = item.extras["media"] ?: return@mapNotNull null
            val thumb = thumbnailOf(original) ?: return@mapNotNull null
            item.copy(
                extras = item.extras + mapOf("media" to thumb, "full" to original),
                pages = item.pages.map { thumbnailOf(it) ?: it },
            )
        }

        /** Old domains the sites moved away from (coomer.su stopped resolving in mid-2025). */
        private val MOVED = mapOf(
            "coomer.su" to "coomer.st", "coomer.party" to "coomer.st",
            "kemono.su" to "kemono.cr", "kemono.party" to "kemono.cr",
        )

        private val HASHTAG = Regex("""#([\p{L}\p{N}_]{2,30})""")

        /** "#Milf #big_tits" → [milf, big_tits] (at most 20). */
        internal fun hashtags(text: String): List<String> =
            HASHTAG.scan(text).map { it.groupValues[1].lowercase() }.distinct().take(20).toList()

        internal fun itemsFromPost(host: String, post: JsonObject): List<MediaItem> {
            fun s(key: String) = (post[key] as? JsonPrimitive)?.contentOrNull

            val postId = s("id") ?: return emptyList()
            val service = s("service")
            val creator = s("user")
            val title = s("title")?.takeIf { it.isNotBlank() }
            val published = s("published")?.let { attempt { Instant.parse(if (it.endsWith("Z")) it else it + "Z") }.getOrNull() }
            // Posts have no tag list, but creators write hashtags in the text ("#milf #latina …"). Use
            // them: they give the recommender and search something real to go on, and let the content
            // filters see what the post says about itself.
            val tags = (listOfNotNull(service, creator?.let { "creator:$it" }) + hashtags(listOfNotNull(title, s("substring"), s("content")).joinToString(" "))).distinct()

            // Collect the main file and any attachments.
            val paths = buildList {
                (post["file"] as? JsonObject)?.get("path")?.let { (it as? JsonPrimitive)?.contentOrNull?.let(::add) }
                (post["attachments"] as? JsonArray)?.forEach { att ->
                    ((att as? JsonObject)?.get("path") as? JsonPrimitive)?.contentOrNull?.let(::add)
                }
            }.distinct()

            fun clean(path: String) = if (path.startsWith("/")) path else "/$path"
            // Videos have no server thumbnail. Pointing the thumbnail at the video itself made the image
            // loader download whole clips (often 100+ MB) just to draw a placeholder, several posts ahead.
            // Use a still from the same post if there is one, otherwise nothing.
            val postStill = paths.firstOrNull { classify(it) == MediaType.IMAGE }
                ?.let { "https://img.$host/thumbnail/data${clean(it)}" }

            val pageUrl = "https://$host/$service/user/$creator/post/$postId"
            fun item(id: String, type: MediaType, media: String, thumb: String?, pages: List<String> = emptyList()) = MediaItem(
                id = id,
                sourceId = SOURCE_ID,
                type = type,
                title = title,
                creator = creator?.let { "$it@$service" },
                tags = tags,
                durationSec = null,
                thumbnailUrl = thumb,
                pageUrl = pageUrl,
                publishedAt = published,
                extras = mapOf("media" to media),
                pages = pages,
            )

            val typed = paths.mapNotNull { path -> classify(path)?.let { it to clean(path) } } // skip pdfs, zips…
            val images = typed.filter { it.first == MediaType.IMAGE }.map { "https://$host/data${it.second}" }
            val out = ArrayList<MediaItem>()
            // A post's images are one set (a comic, a photo shoot): one item you page through, in the
            // order the creator posted them. Split up, the pool kept three pages and the spacer scattered
            // them across the feed, which is why comics were unreadable.
            if (images.size >= 2) {
                out += item("$host/$postId/set", MediaType.IMAGE, images.first(), "https://img.$host/thumbnail/data${typed.first { it.first == MediaType.IMAGE }.second}", pages = images)
            }
            typed.forEachIndexed { index, (type, clean) ->
                if (type == MediaType.IMAGE && images.size >= 2) return@forEachIndexed // in the set
                val media = "https://$host/data$clean"
                val thumb = when (type) {
                    MediaType.IMAGE -> "https://img.$host/thumbnail/data$clean"
                    MediaType.GIF -> media
                    else -> postStill
                }
                out += item("$host/$postId/$index", type, media, thumb)
            }
            return out
        }

        private fun classify(path: String): MediaType? {
            val ext = path.substringAfterLast('.', "").substringBefore('?').lowercase()
            return when (ext) {
                "jpg", "jpeg", "png", "webp", "jpe", "bmp" -> MediaType.IMAGE
                "gif" -> MediaType.GIF
                "mp4", "webm", "m4v", "mov" -> MediaType.VIDEO
                else -> null
            }
        }

        fun canonicalHost(raw: String): String {
            val h = raw.trim().lowercase().removePrefix("https://").removePrefix("http://").substringBefore('/').removePrefix("www.")
            return MOVED[h] ?: h
        }
        private const val PAGE = 50
        private const val FILE_CHECK_EVERY_MS = 5 * 60_000L
        private const val FILE_CHECK_TIMEOUT_MS = 7_000L
        /** Don't page past this; the recent feed that deep is rarely useful and ages out. */
        private const val MAX_OFFSET = 50_000
    }
}
