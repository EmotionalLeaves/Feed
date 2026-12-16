package dev.pfeed.source.photos

import dev.pfeed.source.parse.scan

import dev.pfeed.domain.filter.MinorsFilter
import dev.pfeed.domain.model.AuthContext
import dev.pfeed.domain.model.AuthResult
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import dev.pfeed.domain.model.Page
import dev.pfeed.source.net.CachingAdapter
import dev.pfeed.source.net.HttpJson
import dev.pfeed.source.net.attempt
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Photo sets: the studios' own picture sets of their scenes (BabeSource), each a gallery you swipe
 * through like a comic, credited to its performers and studio. Entry = "newest" / "top-rated" /
 * "most-viewed". Each set's page is read before it's shown, for its pictures and its tags.
 */
@Singleton
class PhotoSetsAdapter @Inject constructor(
    internal val http: HttpJson,
) : CachingAdapter() {
    override val id = SOURCE_ID
    override val displayName = "Photo sets"
    override val requiresAuth = false
    override val maxConcurrency = 2
    override val entriesPerExtend = 1
    override val entryTimeoutMs = 30_000L

    override suspend fun authenticate(ctx: AuthContext) = AuthResult.NotRequired

    override suspend fun entries(): List<String> = BabeSource.SECTIONS

    /** Token = "page:offset": a listing page holds ~76 sets, read [CHUNK] at a time. */
    override suspend fun fetchEntryPage(entry: String, token: String?): EntryPage {
        val page = token?.substringBefore(':')?.toIntOrNull() ?: 1
        val offset = token?.substringAfter(':', "0")?.toIntOrNull() ?: 0
        // BabeSource is sometimes very slow. A listing that hasn't come in 10 s fails fast with a
        // plain reason (instead of the 30 s read timeout), and the sets on it get 12 s to open:
        // the ones that did are shown, the rest come round again in a later session.
        val listed = kotlinx.coroutines.withTimeoutOrNull(FEED_LIST_MS) { BabeSource.parseList(http.getRaw(id, BabeSource.listUrl(entry, page))) }
            ?: throw dev.pfeed.source.SourceException(id, "${BabeSource.HOST} is slow right now (no list within ${FEED_LIST_MS / 1000} s)")
        val items = readAll(listed.drop(offset).take(CHUNK), budgetMs = FEED_GALLERIES_MS)
        val next = when {
            listed.isEmpty() -> null
            offset + CHUNK < listed.size -> "$page:${offset + CHUNK}"
            page >= MAX_PAGES -> null
            else -> "${page + 1}:0"
        }
        return EntryPage(items, next)
    }

    override suspend fun search(query: String, cursor: String?): Page<MediaItem> = cachedSearch(query, cursor) {
        val q = query.trim()
        if (q.isEmpty()) return@cachedSearch emptyList()
        // Search has 14 s for everything. When the site is slow, give up on its listing early and
        // keep whichever galleries have opened by the deadline, instead of returning nothing at all.
        val listed = kotlinx.coroutines.withTimeoutOrNull(SEARCH_LIST_MS) {
            attempt { BabeSource.parseList(http.getRaw(id, BabeSource.searchUrl(q, 1))) }.getOrDefault(emptyList())
        }.orEmpty()
        (readAll(listed.take(SEARCH_LIMIT), budgetMs = SEARCH_GALLERIES_MS) + poolMatches(query)).distinctBy { it.key }
    }

    /** The newest sets (first [n] of the first page), for Discover. */
    suspend fun newest(n: Int = CHUNK): List<MediaItem> =
        attempt { readAll(BabeSource.parseList(http.getRaw(id, BabeSource.listUrl("newest", 1))).take(n)) }.getOrDefault(emptyList())

    private val gate = Semaphore(PAGE_CONCURRENCY)

    /** Opens each listed set; with [budgetMs], returns the ones open by then and drops the rest. */
    private suspend fun readAll(listed: List<BabeSource.Listed>, budgetMs: Long? = null): List<MediaItem> = coroutineScope {
        val jobs = listed.map { l ->
            async { gate.withPermit { attempt { BabeSource.gallery(l, http.getRaw(id, l.url)) }.getOrNull() } }
        }
        val all = if (budgetMs == null) jobs.awaitAll() else kotlinx.coroutines.withTimeoutOrNull(budgetMs) { jobs.awaitAll() }
        val done = all ?: jobs.filter { it.isCompleted && !it.isCancelled }.map { it.await() }.also { jobs.forEach { j -> j.cancel() } }
        done.filterNotNull().filter(MinorsFilter::allows)
    }

    companion object {
        const val SOURCE_ID = "photos"
        private const val CHUNK = 20
        private const val MAX_PAGES = 30
        private const val PAGE_CONCURRENCY = 4
        private const val SEARCH_LIMIT = 16
        private const val SEARCH_LIST_MS = 6_000L
        private const val SEARCH_GALLERIES_MS = 6_000L
        private const val FEED_LIST_MS = 10_000L
        private const val FEED_GALLERIES_MS = 12_000L
    }
}

/** BabeSource's markup, as served in November 2026. */
object BabeSource {
    const val HOST = "babesource.com"
    val SECTIONS = listOf("newest", "top-rated", "most-viewed")

    data class Listed(val id: String, val url: String, val title: String?, val thumb: String?, val count: Int?)

    fun listUrl(section: String, page: Int) = "https://$HOST/$section/" + if (page > 1) "page$page.html" else ""
    fun searchUrl(query: String, page: Int) = "https://$HOST/search/${java.net.URLEncoder.encode(query.lowercase().trim(), "UTF-8").replace("+", "-")}/$page/"

    private val CARD = Regex("""<a class="main-content__card-link" href="(https://babesource\.com/galleries/[a-z0-9-]+-(\d+)\.html)">(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
    private val IMG = Regex("""<img alt="([^"]*)"[^>]*\bsrc="(https://[^"]+\.jpg)"""")
    private val COUNT = Regex("""bs-photo-count">(?:<i[^>]*></i>)?\s*(\d+)""")
    private val PHOTO = Regex("""<a [^>]*class="[^"]*slideshowGalleryImage[^"]*" href="(https://[^"]+\.jpg)"(?: data-msrc="(https://[^"]+)")?""")
    private val KEYWORDS = Regex("""<meta name="keywords" content="([^"]*)"""")
    private val H1 = Regex("""<h1[^>]*>([^<]+)</h1>""")

    fun parseList(html: String): List<Listed> {
        val cards = CARD.scan(html).toList()
        return cards.mapIndexed { i, m ->
            val img = IMG.find(m.groupValues[3])
            val after = html.substring(m.range.last, if (i + 1 < cards.size) cards[i + 1].range.first else minOf(html.length, m.range.last + 600))
            Listed(m.groupValues[2], m.groupValues[1], img?.groupValues?.get(1)?.let(::unescape)?.trim()?.ifEmpty { null }, img?.groupValues?.get(2), COUNT.find(after)?.groupValues?.get(1)?.toIntOrNull())
        }.distinctBy { it.id }
    }

    /** The set behind [l], from its page: every picture (the 1080 px copy where there is one) and its tags. */
    fun gallery(l: Listed, html: String): MediaItem? {
        val pages = PHOTO.scan(html).map { it.groupValues[2].ifEmpty { it.groupValues[1] } }.distinct().toList()
        if (pages.isEmpty()) return null
        val title = l.title ?: H1.find(html)?.groupValues?.get(1)?.let(::unescape)?.trim()
        // "Liz Jordan - Deeper": the performers, then the studio.
        val studio = title?.substringAfterLast(" - ", "")?.trim()?.takeIf { it.isNotEmpty() && it.length <= 40 }
        val keywords = KEYWORDS.find(html)?.groupValues?.get(1)?.split(',')?.map { unescape(it).trim() }?.filter { it.isNotEmpty() }.orEmpty()
        return MediaItem(
            id = "$HOST/${l.id}",
            sourceId = PhotoSetsAdapter.SOURCE_ID,
            type = MediaType.IMAGE,
            title = title,
            creator = studio,
            tags = (listOf("photo set") + keywords.map { it.lowercase() }).distinct().take(20),
            durationSec = null,
            thumbnailUrl = l.thumb,
            pageUrl = l.url,
            publishedAt = null,
            extras = mapOf("media" to pages.first(), "rating" to "e"),
            pages = if (pages.size > 1) pages else emptyList(),
        )
    }

    private fun unescape(s: String) = s.replace("&amp;", "&").replace("&#039;", "'").replace("&quot;", "\"").replace("&lt;", "<").replace("&gt;", ">")
}
