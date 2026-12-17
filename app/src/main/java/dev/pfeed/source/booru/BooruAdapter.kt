package dev.pfeed.source.booru

import dev.pfeed.source.net.attempt
import dev.pfeed.data.repo.BooruKeys
import dev.pfeed.data.settings.BooruFeed
import dev.pfeed.data.settings.DefaultSources
import dev.pfeed.data.settings.SettingsRepository
import dev.pfeed.domain.filter.MinorsFilter
import dev.pfeed.domain.model.AuthContext
import dev.pfeed.domain.model.AuthResult
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.Page
import dev.pfeed.domain.model.StreamInfo
import dev.pfeed.source.SourceException
import dev.pfeed.source.net.CachingAdapter
import dev.pfeed.source.net.HttpJson
import dev.pfeed.source.parse.BooruFamily
import dev.pfeed.source.parse.BooruHtml
import dev.pfeed.source.parse.BooruParser
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Reads image-board APIs across engines (Gelbooru, moebooru, Sankaku, Danbooru/e621; see [BooruFamily]).
 * The user adds a host and optional tag filter; entries are encoded as JSON so the caching base can key on them.
 *
 * rule34.xxx and gelbooru.com refuse anonymous API calls: their feeds are only fetched once the user
 * has saved an API key for them ([BooruKeys]); until then they're skipped rather than failing.
 */
@Singleton
class BooruAdapter @Inject constructor(
    private val settings: SettingsRepository,
    private val http: HttpJson,
    private val json: Json,
    private val keys: BooruKeys,
) : CachingAdapter() {
    override val id = BooruParser.SOURCE_ID
    override val displayName = "Booru (image boards)"
    override val requiresAuth = false
    // Booru servers vary widely in capacity; keep concurrent load low to avoid timeouts
    override val maxConcurrency = 6
    override val entriesPerExtend = 14
    /** Health checks read the newest page, not a random one. */
    override val probeToken: String? = "0"

    override suspend fun authenticate(ctx: AuthContext) = AuthResult.NotRequired

    // Two feeds per board per round: polite to each site, and every round spans many boards.
    override val maxPerGroupPerExtend = 2
    override fun groupOf(entry: String): String = HOST_IN_ENTRY.find(entry)?.groupValues?.get(1)?.lowercase() ?: entry

    /** Cache of post-page → resolved file URL, so replays and re-renders don't re-fetch. */
    private val resolvedCache = java.util.concurrent.ConcurrentHashMap<String, StreamInfo>()

    /**
     * HTML-fallback items (rule34/gelbooru without a key) carry only a still thumbnail. When one is
     * actually viewed, fetch its post page and pull out the real file: a `<video>`/`<source>` for
     * clips, the full-size `<img id="image">` or "Original image" link for stills. This is what makes
     * those posts play/show full-size instead of sitting on a single frame.
     */
    override suspend fun resolveStream(item: MediaItem): StreamInfo {
        if (item.extras["resolve"] != "page") return super.resolveStream(item)
        val page = item.pageUrl.takeIf { it.startsWith("http") } ?: return super.resolveStream(item)
        resolvedCache[page]?.let { return it }
        val resolved = attempt { resolvePostPage(page) }.getOrNull() ?: run {
            // Couldn't fetch/parse the page: fall back to the thumbnail so something still shows.
            return super.resolveStream(item)
        }
        resolvedCache[page] = resolved
        return resolved
    }

    private suspend fun resolvePostPage(page: String): StreamInfo {
        val html = http.getRaw(id, page)
        val media = BooruHtml.mediaFromPostPage(html, page) ?: throw SourceException(id, "No media on post page")
        return StreamInfo.Direct(media.url, mimeType = null)
    }

    /** Encoded entries for the last feed list seen (by identity): there are a thousand-plus of them. */
    @Volatile private var encoded: Pair<List<BooruFeed>, List<String>>? = null

    override suspend fun entries(): List<String> {
        val s = settings.get()
        // AI-only boards aren't even asked when AI art is hidden.
        val feeds = if (s.hideAiArt) s.booruFeeds.filterNot { dev.pfeed.domain.filter.AiArt.HOSTS.contains(BooruFamily.bareHost(it.host)) } else s.booruFeeds
        encoded?.let { (src, out) -> if (src == feeds) return out }
        val out = feeds
            .filterNot { DefaultSources.isSfwOnlyHost(it.host) }
            .map { json.encodeToString(BooruFeed.serializer(), it) }
        encoded = feeds to out
        return out
    }

    /**
     * Token = page index (0-based). A fresh start opens on a random page among the first few, so
     * each launch doesn't open on the same newest posts; if that page is past the end of a small
     * tag, it falls back to the first page.
     */
    override suspend fun fetchEntryPage(entry: String, token: String?): EntryPage {
        val feed = json.decodeFromString(BooruFeed.serializer(), entry)
        val start = token?.toIntOrNull() ?: Random.nextInt(0, RANDOM_START_PAGES)
        var page = start
        val poolOrder = feed.tags?.trim()?.removePrefix(POOLS_PREFIX)?.takeIf { feed.tags.trim().startsWith(POOLS_PREFIX) }
        if (poolOrder != null) {
            val comics = fetchPools(feed.host, poolOrder, page)
            return EntryPage(comics, if (comics.isEmpty() || page + 1 >= MAX_PAGES) null else (page + 1).toString())
        }
        var items = fetchPosts(feed.host, feed.tags, page)
        if (items.isEmpty() && token == null && start > 0) {
            page = 0
            items = fetchPosts(feed.host, feed.tags, page)
        }
        val next = if (items.isEmpty() || page + 1 >= MAX_PAGES) null else (page + 1).toString()
        return EntryPage(items, next)
    }

    /**
     * Searches every configured board in parallel (each with its own deadline, so one slow board
     * doesn't sink the rest), plus anything already loaded in the feed. Multi-word queries become
     * one board tag ("rough sex" → rough_sex), which is how boards name tags.
     */
    override suspend fun search(query: String, cursor: String?): Page<MediaItem> = cachedSearch(query, cursor) {
        val tag = toTag(query)
        if (tag.isEmpty()) return@cachedSearch emptyList()
        val hosts = settings.get().booruFeeds.map { BooruFamily.bareHost(it.host) }.distinct()
            .filterNot { DefaultSources.isSfwOnlyHost(it) || (settings.get().hideAiArt && it in dev.pfeed.domain.filter.AiArt.HOSTS) }
        // "rough sex" → the tag rough_sex, and also rough + sex as two tags (boards AND them;
        // Danbooru allows two tags for anonymous users, so at most two words).
        val words = query.trim().lowercase().removePrefix("#").split(Regex("\\s+")).filter { it.isNotBlank() }
        val queries = buildList {
            add(tag)
            if (words.size >= 2) add(words.take(2).joinToString(" "))
        }.distinct()
        val remote = coroutineScope {
            hosts.flatMap { host -> queries.map { host to it } }.map { (host, q) ->
                async {
                    withTimeoutOrNull(SEARCH_HOST_TIMEOUT_MS) {
                        attempt { fetchPosts(host, q, 0) }.getOrDefault(emptyList())
                    }.orEmpty()
                }
            }.awaitAll()
        }
        val merged = (interleaveLists(remote) + poolMatches(query)).distinctBy { it.key }
        merged
    }

    /**
     * Fetch posts from one board. Strategy:
     * 1. If the user saved an API key, use it (higher rate limits, reliable).
     * 2. Otherwise try the API without a key (works on many boards, and some gelbooru-engine boards
     *    allow limited anonymous access).
     * 3. If the keyless API call gets a non-JSON response (how rule34/gelbooru say "need a key"),
     *    fall back to scraping the public HTML search page, which doesn't need auth.
     */
    private suspend fun fetchPosts(host: String, tags: String?, page: Int): List<MediaItem> {
        val bare = BooruFamily.bareHost(host)
        val creds = credentialParams(bare)
        val canUseHtml = creds.isEmpty() && BooruFamily.of(bare) == BooruFamily.GELBOORU
        // These boards' APIs answer nothing useful without a key (rule34.xxx: "Missing
        // authentication", gelbooru.com: 401, realbooru.com: API offline), so go straight to the web
        // page instead of spending a request to find that out every time.
        if (canUseHtml && bare in WEB_ONLY_WITHOUT_KEY) return fetchPostsHtml(bare, tags, page)

        val url = postsUrl(bare, tags, page) + creds
        val api = try {
            BooruParser.parse(http.get(id, url), bare)
        } catch (e: SourceException) {
            if (creds.isNotEmpty() && e.isAuthError) {
                throw SourceException(id, "$bare rejected the API key. Check it in Settings → Sources.", isAuthError = true, cause = e)
            }
            if (!canUseHtml) throw e
            return attempt { fetchPostsHtml(bare, tags, page) }.getOrElse { throw e }
        }
        // An answer with no posts can also be "need a key" said as valid JSON; the page knows better.
        if (api.isEmpty() && canUseHtml && page == 0) return attempt { fetchPostsHtml(bare, tags, page) }.getOrDefault(api)
        return api
    }

    /**
     * HTML fallback for gelbooru-engine boards (rule34.xxx, gelbooru.com) that reject keyless API
     * calls. Parses the public search page to extract thumbnail URLs and post IDs, then fetches
     * the full-size image URL from each post's HTML page in the background. Only the thumbnail is
     * available immediately; the full image resolves on play.
     */
    private suspend fun fetchPostsHtml(host: String, tags: String?, page: Int): List<MediaItem> {
        val base = "https://$host"
        // Same exclusions as the API path: this is the default route for rule34/gelbooru without a key.
        val enc = fullQuery(host, tags).let { if (it.isEmpty()) "" else URLEncoder.encode(it, "UTF-8") }
        val tagsParam = if (enc.isEmpty()) "" else "&tags=$enc"
        val url = "$base/index.php?page=post&s=list&pid=${page * 42}$tagsParam"

        val html = try {
            http.getRaw(id, url)
        } catch (e: SourceException) {
            throw e
        }
        return BooruHtml.parseListing(html, host)
    }

    private suspend fun credentialParams(host: String): String {
        val key = keys.get(host) ?: return ""
        return "&api_key=" + URLEncoder.encode(key.apiKey, "UTF-8") + "&user_id=" + URLEncoder.encode(key.userId, "UTF-8")
    }

    /**
     * API URL for the board's engine and page:
     * - Gelbooru engine: /index.php?page=dapi…&pid=N (0-based)
     * - moebooru (konachan, yande.re): /post.json?page=N (1-based)
     * - Sankaku: /post/index.json?page=N (1-based)
     * - Danbooru/e621 and others: /posts.json?page=N (1-based)
     *
     * Boards that accept long tag queries also get negative tags from [MinorsFilter] so those posts
     * aren't fetched at all; Danbooru caps anonymous searches at 2 tags, so there the post filter
     * does the work instead.
     */
    /**
     * The full tag query sent to a board: the feed's tags, plus — where the board accepts long
     * queries — the negative tags that keep content involving minors out at the source, and a rating
     * exclusion so safe-rated (non-adult) posts aren't sent at all. Danbooru limits anonymous
     * searches to two tags, so there both are enforced on the parsed posts instead.
     */
    private fun fullQuery(host: String, tags: String?): String {
        val family = BooruFamily.of(host)
        val e621Engine = host.endsWith("e621.net") || host.endsWith("e6ai.net")
        // Gelbooru-engine and e621 accept long queries. Moebooru (yande.re, Konachan) caps anonymous
        // searches at 6 tags and Danbooru at 2, so those get no negative list (the parsed posts are
        // filtered instead), and Moebooru gets the one-tag rating exclusion only when there's room.
        val longQueries = family == BooruFamily.GELBOORU || e621Engine
        val base = tags?.trim()?.takeIf { it.isNotEmpty() }
        val baseCount = base?.split(' ')?.count { it.isNotBlank() } ?: 0
        val asksRating = base?.split(' ')?.any { it.startsWith("rating:") || it.startsWith("-rating:") } == true
        val notSafe = when {
            asksRating -> null
            host.endsWith("gelbooru.com") -> "-rating:general -rating:sensitive"
            family == BooruFamily.GELBOORU -> "-rating:safe"
            e621Engine -> "-rating:s"
            family == BooruFamily.MOEBOORU && baseCount <= 4 -> "-rating:s"
            else -> null
        }
        // My Little Pony is a big share of e621 and the rule34 boards. Unless the query is about it
        // or the user has opened that niche, leave it out at the source so the feed's candidates
        // are what people came for (it's still one tap away on a pony tag page).
        val askedPony = base?.split(' ')?.any { dev.pfeed.domain.reco.Niche.isMlpTag(it.removePrefix("-")) || it.contains("pony") } == true
        val noPony = "-my_little_pony".takeIf {
            longQueries && !askedPony && dev.pfeed.domain.reco.Niche.MLP !in dev.pfeed.domain.reco.Spread.openNiches
        }
        return listOfNotNull(base, MinorsFilter.booruNegativeTags.takeIf { longQueries }, notSafe, noPony).joinToString(" ")
    }

    /**
     * Pools are a board's ordered multi-page sets — on e621 and Danbooru, mostly comics. Each pool
     * becomes one gallery item with its pages in reading order. [order] is "recent" (last updated)
     * or "new". Two requests per pool (the pool list is shared), spaced out for e621's rate limit.
     */
    private suspend fun fetchPools(host: String, order: String, page: Int): List<MediaItem> {
        val bare = BooruFamily.bareHost(host)
        if (BooruFamily.of(bare) != BooruFamily.DANBOORU) return emptyList() // e621 and Danbooru share this API
        val base = BooruFamily.apiBase(bare)
        val creds = credentialParams(bare)
        val sort = if (order == "new") "created_at" else "updated_at"
        val list = http.get(id, "$base/pools.json?search[category]=series&search[order]=$sort&limit=$POOLS_PER_PAGE&page=${page + 1}$creds")
        val pools = (list as? kotlinx.serialization.json.JsonArray).orEmpty().mapNotNull { it as? kotlinx.serialization.json.JsonObject }
        val out = ArrayList<MediaItem>()
        for (pool in pools) {
            val poolId = (pool["id"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toLongOrNull() ?: continue
            val count = (pool["post_count"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull() ?: 0
            if (count < MIN_POOL_PAGES || count > MAX_POOL_PAGES) continue
            val name = (pool["name"] as? kotlinx.serialization.json.JsonPrimitive)?.content
            val postIds = (pool["post_ids"] as? kotlinx.serialization.json.JsonArray).orEmpty()
                .mapNotNull { (it as? kotlinx.serialization.json.JsonPrimitive)?.content?.toLongOrNull() }
            kotlinx.coroutines.delay(POOL_DELAY_MS)
            val posts = attempt {
                BooruParser.parse(http.get(id, "$base/posts.json?limit=320&tags=" + URLEncoder.encode("pool:$poolId", "UTF-8") + creds), bare)
            }.getOrDefault(emptyList())
            poolGallery(bare, poolId, name, postIds, posts)?.let(out::add)
        }
        return out
    }

    private fun postsUrl(host: String, tags: String?, page: Int): String {
        val family = BooruFamily.of(host)
        val base = BooruFamily.apiBase(host)
        val query = fullQuery(host, tags)
        val tagsParam = if (query.isEmpty()) "" else "&tags=" + URLEncoder.encode(query, "UTF-8")
        return when (family) {
            BooruFamily.GELBOORU -> "$base/index.php?page=dapi&s=post&q=index&json=1&limit=40&pid=$page$tagsParam"
            BooruFamily.MOEBOORU -> "$base/post.json?limit=40&page=${page + 1}$tagsParam"
            BooruFamily.SANKAKU -> "$base/posts/keyset?limit=40&page=${page + 1}$tagsParam"
            BooruFamily.DANBOORU -> "$base/posts.json?limit=40&page=${page + 1}$tagsParam"
        }
    }

    companion object {
        /** Feed tags "pools:recent" / "pools:new" list a board's pools instead of posts. */
        const val POOLS_PREFIX = "pools:"
        private const val POOLS_PER_PAGE = 8
        private const val MIN_POOL_PAGES = 3
        private const val MAX_POOL_PAGES = 80
        private const val POOL_DELAY_MS = 600L

        /**
         * One gallery for a pool: its posts in the pool's order, keeping only adult image pages (a
         * comic with a safe cover still reads from the next page), or null if that leaves too few.
         * The pages' tags are pooled, so a blocked tag on any page blocks the whole comic.
         */
        internal fun poolGallery(host: String, poolId: Long, name: String?, order: List<Long>, posts: List<MediaItem>): MediaItem? {
            val byId = posts.associateBy { it.id.substringAfterLast('/').toLongOrNull() }
            val ordered = order.mapNotNull { byId[it] }.ifEmpty { posts }
            val pages = ordered.filter { it.type == dev.pfeed.domain.model.MediaType.IMAGE && dev.pfeed.domain.filter.ContentRating.isAdult(it) }
            if (pages.size < MIN_POOL_PAGES) return null
            val first = pages.first()
            val firstMedia = first.extras["media"] ?: return null
            return MediaItem(
                id = "$host/pool/$poolId",
                sourceId = BooruParser.SOURCE_ID,
                type = dev.pfeed.domain.model.MediaType.IMAGE,
                title = name?.replace('_', ' ')?.trim()?.takeIf { it.isNotBlank() },
                creator = first.creator,
                tags = (listOf("comic") + pages.flatMap { it.tags }).distinct().take(250),
                durationSec = null,
                thumbnailUrl = first.thumbnailUrl,
                pageUrl = "https://$host/pools/$poolId",
                publishedAt = pages.mapNotNull { it.publishedAt }.maxOrNull(),
                extras = buildMap {
                    put("media", firstMedia)
                    put("rating", "e")
                    pages.mapNotNull { it.extras["score"]?.toLongOrNull() }.maxOrNull()?.let { put("score", it.toString()) }
                },
                pages = pages.mapNotNull { it.extras["media"] },
            )
        }

        private val WEB_ONLY_WITHOUT_KEY = setOf("rule34.xxx", "gelbooru.com", "realbooru.com")
        private val HOST_IN_ENTRY = Regex(""""host"\s*:\s*"([^"]+)"""")
        private const val RANDOM_START_PAGES = 4
        /** Most boards refuse deep pages for anonymous users (Danbooru: 1000); stop well before. */
        private const val MAX_PAGES = 200
        private const val SEARCH_HOST_TIMEOUT_MS = 6_000L

        internal fun toTag(query: String): String =
            query.trim().lowercase().removePrefix("#").replace(Regex("\\s+"), "_")

        internal fun <T> interleaveLists(lists: List<List<T>>): List<T> {
            val out = ArrayList<T>(lists.sumOf { it.size })
            val max = lists.maxOfOrNull { it.size } ?: 0
            for (i in 0 until max) for (l in lists) if (i < l.size) out += l[i]
            return out
        }
    }
}
