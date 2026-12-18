package dev.pfeed.catalog

import dev.pfeed.data.settings.BooruFeed
import dev.pfeed.domain.catalog.FeedKind
import dev.pfeed.domain.filter.HardRules
import dev.pfeed.source.net.HttpJson
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/** A feed found on a site's own index, before its health check. */
data class Candidate(
    val source: String,
    val host: String,
    /** The adapter's entry string, exactly as the app stores it. */
    val entry: String,
    /** What people see: the tag, category or channel name, readable. */
    val name: String,
    val kind: FeedKind,
    /** How big the site says it is (posts, videos), for ordering and scoring. */
    val siteCount: Int,
    val drawn: Boolean,
    /** A site search for this name: the results must actually be about it (see CatalogBuild.check). */
    val matchName: Boolean = false,
)

/** Walks one site's own indexes (tag lists, category pages) for feeds. */
interface Discovery {
    val source: String
    val host: String
    /** Up to [limit] candidates, biggest first. */
    suspend fun discover(limit: Int): List<Candidate>
}

/** Tags with no feed value of their own (image quality, translation and request markers). */
private val JUNK_TAGS = setOf(
    "highres", "absurdres", "lowres", "tagme", "translated", "translation_request", "commentary",
    "commentary_request", "english_commentary", "jpeg_artifacts", "text", "artist_name", "signature",
    "watermark", "web_address", "bad_id", "bad_pixiv_id", "duplicate", "md5_mismatch", "resized",
    "upscaled", "simple_background", "white_background", "transparent_background", "partially_translated",
    "check_translation", "symbol-only_commentary", "official_art", "scan", "game_cg", "artist_request",
    "character_request", "copyright_request", "source_request", "hi_res", "absurd_res", "conditional_dnp",
    "unknown_artist", "invalid_tag", "invalid_color", "invalid_background", "colored", "monochrome",
    "greyscale", "sketch", "digital_media_(artwork)", "2024", "2025", "2026",
)

/**
 * Image boards with a JSON tag index sorted by post count: Danbooru engine (danbooru, aibooru),
 * e621 engine (e621, e6ai) and Moebooru (yande.re, konachan). Each tag big enough to be a stream
 * becomes a candidate; the health check then asks the board for its explicit posts.
 */
class BooruTagDiscovery(
    override val host: String,
    private val engine: Engine,
    private val http: HttpJson,
    private val json: Json,
    private val minPosts: Int = 40,
) : Discovery {
    enum class Engine { DANBOORU, E621, MOEBOORU }

    override val source = "booru"

    private val headers = mapOf("User-Agent" to "PrivateFeed-catalog/1.0 (by EmotionalLeaves on GitHub)")

    override suspend fun discover(limit: Int): List<Candidate> {
        val out = ArrayList<Candidate>()
        val seen = HashSet<String>()
        var page = 1
        val perPage = when (engine) { Engine.E621 -> 320; Engine.MOEBOORU -> 500; Engine.DANBOORU -> 1000 }
        while (out.size < limit && page <= 200) {
            val url = when (engine) {
                Engine.DANBOORU -> "https://$host/tags.json?search[order]=count&search[hide_empty]=yes&limit=$perPage&page=$page"
                Engine.E621 -> "https://$host/tags.json?search[order]=count&search[hide_empty]=yes&limit=$perPage&page=$page"
                Engine.MOEBOORU -> "https://$host/tag.json?order=count&limit=$perPage&page=$page"
            }
            val rows = try {
                http.get(source, url, headers) as? JsonArray
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                println("CATALOG $host index page $page failed: ${e.message ?: e.javaClass.simpleName}")
                null
            } ?: break
            if (rows.isEmpty()) break
            var smallest = Int.MAX_VALUE
            for (row in rows) {
                val o = row as? JsonObject ?: continue
                val name = o["name"]?.jsonPrimitive?.contentOrNull?.trim() ?: continue
                val count = (o["post_count"] ?: o["count"])?.jsonPrimitive?.intOrNull ?: 0
                val cat = (o["category"] ?: o["type"])?.jsonPrimitive?.intOrNull ?: 0
                smallest = minOf(smallest, count)
                if (count < minPosts || !seen.add(name)) continue
                val kind = kindOf(cat) ?: continue
                if (name in JUNK_TAGS || name.contains(':') || name.startsWith("rating") || name.length > 80) continue
                if (!HardRules.allowsFeed(source, host, name)) continue
                out += Candidate(
                    source = source,
                    host = host,
                    entry = json.encodeToString(BooruFeed.serializer(), BooruFeed(host, query(name))),
                    name = name.replace('_', ' '),
                    kind = kind,
                    siteCount = count,
                    drawn = !HardRules.isRealSource(source, host),
                )
                if (out.size >= limit) break
            }
            if (smallest < minPosts) break
            page++
            delay(if (engine == Engine.E621) 1_100 else 400)
        }
        return out
    }

    /** The tag query the adapter sends, in each engine's convention (as SourceCatalog does). */
    private fun query(tag: String): String = when (engine) {
        // Anonymous Danbooru searches allow two tags: the rating and the tag.
        Engine.DANBOORU -> "rating:explicit $tag"
        Engine.E621, Engine.MOEBOORU -> "$tag rating:e"
    }

    private fun kindOf(category: Int): FeedKind? = when (engine) {
        Engine.DANBOORU -> when (category) { 0 -> FeedKind.TAG; 1 -> FeedKind.ARTIST; 3 -> FeedKind.FRANCHISE; 4 -> FeedKind.CHARACTER; else -> null }
        Engine.E621 -> when (category) { 0, 5 -> FeedKind.TAG; 1 -> FeedKind.ARTIST; 3 -> FeedKind.FRANCHISE; 4 -> FeedKind.CHARACTER; else -> null }
        Engine.MOEBOORU -> when (category) { 0 -> FeedKind.TAG; 1, 5 -> FeedKind.ARTIST; 3 -> FeedKind.FRANCHISE; 4 -> FeedKind.CHARACTER; else -> null }
    }
}

/**
 * Gelbooru-engine boards (gelbooru, tbib, xbooru, realbooru, hypnohub): their APIs need a key, but the
 * public tag list page (sorted by post count) is enough to find feeds. Two layouts exist (the count
 * in its own cell, or in a span after the name); both are read.
 */
class GelbooruTagDiscovery(
    override val host: String,
    private val http: HttpJson,
    private val json: Json,
    private val minPosts: Int = 40,
) : Discovery {
    override val source = "booru"

    private val row = Regex("""<tr[^>]*>(.*?)</tr>""", RegexOption.DOT_MATCHES_ALL)
    private val typeAndTag = Regex("""tag-type-([a-z]+)"\s*>\s*<a href="[^"]*tags=([^"]*)"""")
    private val spanCount = Regex("""tag-count">\s*(\d+)\s*<""")
    private val cellCount = Regex("""<td>\s*(\d+)\s*</td>""")
    private val pid = Regex("""pid=(\d+)""")

    /**
     * These lists are long (50 tags a page) and slow to walk, so each build reads one window of
     * [WINDOW_PAGES] pages, the window moving on with every build; feeds from the other windows are
     * carried over until their window comes round again (well inside the 30 days a feed stays).
     */
    override suspend fun discover(limit: Int): List<Candidate> {
        val out = ArrayList<Candidate>()
        val seen = HashSet<String>()
        val first = runCatching { http.getRaw(source, "https://$host/index.php?page=tags&s=list&sort=desc&order_by=index_count&pid=0") }.getOrNull()
        val pids = first?.let { f -> pid.findAll(f).map { it.groupValues[1].toInt() }.filter { it > 0 }.toList() }.orEmpty()
        val stepGuess = pids.minOrNull() ?: 50
        // The page links end with the last page: the list is no longer than that.
        val lastPage = (pids.maxOrNull() ?: Int.MAX_VALUE) / stepGuess + 1
        val totalPages = minOf(limit / stepGuess, lastPage).coerceAtLeast(1)
        val cycles = ((totalPages + WINDOW_PAGES - 1) / WINDOW_PAGES).coerceAtLeast(1)
        val window = ((System.currentTimeMillis() / BUILD_MS) % cycles).toInt()
        var offset = window * WINDOW_PAGES * stepGuess
        println("CATALOG $host tag list: window ${window + 1} of $cycles (from tag ${offset + 1})")
        var step = 0
        var pages = 0
        while (out.size < limit && pages < WINDOW_PAGES) {
            pages++
            val html = try {
                if (offset == 0 && first != null) first
                else http.getRaw(source, "https://$host/index.php?page=tags&s=list&sort=desc&order_by=index_count&pid=$offset")
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                println("CATALOG $host tag page at $offset failed: ${e.message ?: e.javaClass.simpleName}")
                break
            }
            if (step == 0) step = pid.findAll(html).map { it.groupValues[1].toInt() }.filter { it > 0 }.minOrNull() ?: 50
            var rows = 0
            var smallest = Int.MAX_VALUE
            for (m in row.findAll(html)) {
                val r = m.groupValues[1]
                val t = typeAndTag.find(r) ?: continue
                rows++
                val type = t.groupValues[1]
                val name = java.net.URLDecoder.decode(t.groupValues[2].replace("&amp;", "&"), "UTF-8").trim()
                val count = (spanCount.find(r) ?: cellCount.find(r))?.groupValues?.get(1)?.toIntOrNull() ?: 0
                smallest = minOf(smallest, count)
                val kind = when (type) {
                    "general" -> FeedKind.TAG
                    "artist" -> FeedKind.ARTIST
                    "copyright" -> FeedKind.FRANCHISE
                    "character" -> FeedKind.CHARACTER
                    else -> null
                } ?: continue
                if (name.isEmpty() || count < minPosts || !seen.add(name)) continue
                if (name in JUNK_TAGS || name.contains(':') || name.length > 80) continue
                if (!HardRules.allowsFeed(source, host, name)) continue
                out += Candidate(
                    source = source,
                    host = host,
                    entry = json.encodeToString(BooruFeed.serializer(), BooruFeed(host, name)),
                    name = name.replace('_', ' '),
                    kind = kind,
                    siteCount = count,
                    drawn = !HardRules.isRealSource(source, host),
                )
                if (out.size >= limit) break
            }
            if (rows == 0 || smallest < minPosts) break
            offset += step
            delay(400)
        }
        return out
    }

    private companion object {
        const val WINDOW_PAGES = 120
        const val BUILD_MS = 45 * 60_000L
    }
}

/**
 * Tube sites: their own tag, category and performer index pages. Each entry is the site's own
 * listing for that term ("host|term"), the same entry format the app's tube adapter pages through.
 */
class TubeIndexDiscovery(
    override val host: String,
    private val http: HttpJson,
    /** Index pages: a URL with {page} (1-based) or a fixed URL, and how to read a row. */
    val indexes: List<Index>,
) : Discovery {
    /**
     * window > 0: read only that many pages per build, a different stretch each build (by the clock),
     * so a long index is covered over several builds; its feeds stay listed for 30 days in between.
     */
    data class Index(val url: String, val pattern: Regex, val kind: FeedKind, val maxPages: Int = 1, val slugGroup: Int = 1, val countGroup: Int = 0, val window: Int = 0) {
        fun pages(nowMs: Long = System.currentTimeMillis()): IntRange {
            if (window <= 0 || window >= maxPages) return 1..maxPages
            val cycles = (maxPages + window - 1) / window
            val start = 1 + ((nowMs / (45L * 60_000)) % cycles).toInt() * window
            return start..minOf(start + window - 1, maxPages)
        }
    }

    override val source = "tube"

    override suspend fun discover(limit: Int): List<Candidate> {
        val out = ArrayList<Candidate>()
        val seen = HashSet<String>()
        for (ix in indexes) {
            val range = ix.pages()
            for (page in range) {
                if (out.size >= limit) return out
                val url = ix.url.replace("{page}", page.toString())
                val html = try {
                    // A browser's User-Agent: some sites serve their index only to browsers.
                    http.getRaw(source, url, mapOf("User-Agent" to BROWSER_UA, "Accept-Language" to "en-US,en;q=0.9"))
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    println("CATALOG $host index $url failed: ${e.message ?: e.javaClass.simpleName}")
                    break
                }
                if (page == range.first && ix.pattern.find(html) == null) println("CATALOG $host index $url: no links matched (${html.length} bytes)")
                var found = 0
                for (m in ix.pattern.findAll(html)) {
                    val slug = m.groupValues[ix.slugGroup].trim().trim('/')
                    val term = java.net.URLDecoder.decode(slug, "UTF-8")
                        // XVideos model pages carry suffixes: "riley-reid-1-model", "rosie-rider-model2".
                        .replace(Regex("(-\\d+)?-model\\d*$"), "").replace(Regex("-\\d+$"), "")
                        // Eporner adds a short id to some names: "alina-lopez-oq8l2".
                        .replace(Regex("-(?=[a-z]*\\d)[a-z0-9]{5}$"), "")
                        .replace('-', ' ').replace('+', ' ').trim()
                    if (term.length < 2 || term.length > 60 || !seen.add(term.lowercase())) continue
                    found++
                    if (term.lowercase() in SKIP_TERMS) continue
                    if (!HardRules.allowsFeed(source, host, term)) continue
                    val count = if (ix.countGroup > 0) m.groupValues[ix.countGroup].filter { it.isDigit() }.toIntOrNull() ?: 0 else 0
                    // A performer feed is the site's search for her name: it must come back about her.
                    out += Candidate(source, host, "$host|$term", term.replaceFirstChar { it.uppercase() }, ix.kind, count, drawn = false, matchName = ix.kind == FeedKind.PERFORMER)
                    if (out.size >= limit) return out
                }
                if (found == 0) break
                delay(800)
            }
        }
        return out
    }

    companion object {
        private const val BROWSER_UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Mobile Safari/537.36"

        /** Index links that aren't a stream of their own (sorting, quality and format filters). */
        private val SKIP_TERMS = setOf("all", "new", "top", "best", "popular", "trending", "hd", "4k", "1080p", "720p", "60fps", "hd 1080p", "4k porn", "categories", "tags", "pornstars")

        /**
         * Tube sites with no index read here: they take part through their own search, looking up the
         * performers the other sites list (each site's listing for a performer is a feed of its own).
         * Not here: sleazyneasy.com (answers GitHub with HTTP 403).
         */
        val SEARCH_ONLY = listOf(
            "tube8.com", "empflix.com", "pornhat.com", "porndig.com", "perfectgirls.xxx", "ok.xxx", "porngo.com", "3movs.com",
            "anysex.com", "zbporn.com", "katestube.com", "pornwhite.com", "vikiporn.com", "fetishshrine.com",
            "pornicom.com", "txxx.com", "hclips.com", "upornia.com", "tubepornclassic.com", "vxxx.com", "hdzog.com", "manysex.com",
            "hotmovs.com", "inporn.com", "alotporn.com", "freeporn8.com", "bigtitslust.com", "drtuber.com", "nuvid.com", "iceporn.com",
            "xfreehd.com", "youjizz.com", "thisvid.com", "pornone.com",
            "rule34video.com", "erome.com", "analdin.com", "thegay.com", "shemalez.com", "xhamster.com",
        )

        fun searchOnly(http: HttpJson): List<TubeIndexDiscovery> = SEARCH_ONLY.map { TubeIndexDiscovery(it, http, emptyList()) }

        fun sites(http: HttpJson): List<TubeIndexDiscovery> = listOf(
            TubeIndexDiscovery("xvideos.com", http, listOf(
                Index("https://www.xvideos.com/tags", Regex("""<a href="/tags/([^"]+)"[^>]*><b>[^<]+</b><span class="navbadge[^"]*">([^<]+)</span>"""), FeedKind.TAG, countGroup = 2),
                Index("https://www.xvideos.com/pornstars-index", Regex("""href="/(?:pornstars|models)/([a-z0-9-]+)""""), FeedKind.PERFORMER),
                Index("https://www.xvideos.com/pornstars-index/{page}", Regex("""href="/(?:pornstars|models)/([a-z0-9-]+)""""), FeedKind.PERFORMER, maxPages = 600, window = 100),
            )),
            TubeIndexDiscovery("porntrex.com", http, listOf(
                Index("https://www.porntrex.com/categories/", Regex("""href="https://www\.porntrex\.com/categories/([a-z0-9-]+)/""""), FeedKind.CATEGORY),
                Index("https://www.porntrex.com/models/{page}/", Regex("""href="https://www\.porntrex\.com/models/([a-z0-9-]+)/""""), FeedKind.PERFORMER, maxPages = 400, window = 60),
            )),
            TubeIndexDiscovery("pornhub.com", http, listOf(
                Index("https://www.pornhub.com/categories", Regex("""<a href="/video\?c=\d+" alt="([^"]+)""""), FeedKind.CATEGORY),
                Index("https://www.pornhub.com/pornstars?page={page}", Regex("""href="/pornstar/([a-z0-9-]+)""""), FeedKind.PERFORMER, maxPages = 1500, window = 150),
            )),
            // YouPorn's performer list (about 900 pages), a window per build; it also searches for the others'.
            TubeIndexDiscovery("youporn.com", http, listOf(
                Index("https://www.youporn.com/pornstars/?page={page}", Regex("""href="/pornstar/([a-z0-9-]+)/""""), FeedKind.PERFORMER, maxPages = 900, window = 100),
            )),
            TubeIndexDiscovery("eporner.com", http, listOf(
                Index("https://www.eporner.com/cats/", Regex("""href="/cat/([a-z0-9-]+)/""""), FeedKind.CATEGORY),
                // Its performer list, A to Z, a different stretch each build.
                Index("https://www.eporner.com/pornstar-list/{page}/", Regex("""href="/pornstar/([a-z0-9-]+)/""""), FeedKind.PERFORMER, maxPages = 1200, window = 100),
            )),
            TubeIndexDiscovery("redtube.com", http, listOf(Index("https://www.redtube.com/categories", Regex("""href="/redtube/([a-z0-9-]+)""""), FeedKind.CATEGORY))),
            TubeIndexDiscovery("tnaflix.com", http, listOf(Index("https://www.tnaflix.com/categories", Regex("""href="(?:https://www\.tnaflix\.com)?/([a-z0-9-]+)-porn""""), FeedKind.CATEGORY))),
        )
    }
}

/**
 * RedGIFs: its tag list (every tag with how many clips it has). Each tag is a feed of that tag's
 * trending clips, the entry format the app's RedGIFs adapter pages through.
 */
class RedgifsDiscovery(private val http: HttpJson, private val minClips: Int = 200) : Discovery {
    override val source = "redgifs"
    override val host = "redgifs.com"
    private val ua = mapOf("User-Agent" to "Mozilla/5.0 (Android; Mobile) PrivateFeed/2")

    override suspend fun discover(limit: Int): List<Candidate> {
        val token = try {
            ((http.get(source, "https://api.redgifs.com/v2/auth/temporary", ua) as? JsonObject)?.get("token"))?.jsonPrimitive?.contentOrNull
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            println("CATALOG redgifs token failed: ${e.message}")
            null
        } ?: return emptyList()
        val headers = ua + ("Authorization" to "Bearer $token")
        val rows = try {
            val root = http.get(source, "https://api.redgifs.com/v1/tags", headers)
            ((root as? JsonObject)?.get("tags") as? JsonArray) ?: (root as? JsonArray)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            println("CATALOG redgifs tag list failed: ${e.message}")
            null
        } ?: return emptyList()
        val tags = rows.mapNotNull { r ->
            val o = r as? JsonObject ?: return@mapNotNull null
            val name = o["name"]?.jsonPrimitive?.contentOrNull?.trim() ?: return@mapNotNull null
            val count = o["count"]?.jsonPrimitive?.intOrNull ?: 0
            if (count < minClips || name.length < 2 || !HardRules.allowsFeed(source, host, name)) return@mapNotNull null
            Candidate(source, host, name, name, FeedKind.TAG, count, drawn = false)
        }.sortedByDescending { it.siteCount }.take(limit / 2)
        return tags + creators(headers, limit - tags.size)
    }

    /**
     * Creators, from RedGIFs' creator directory (trending first): each creator's own clips are a
     * feed ("u:name", as RedgifsAdapter reads it). An answer in a shape this doesn't know is printed
     * once, so the next build's log shows what to read.
     */
    private suspend fun creators(headers: Map<String, String>, limit: Int): List<Candidate> {
        val out = LinkedHashMap<String, Candidate>()
        var page = 1
        var shown = false
        while (out.size < limit && page <= CREATOR_PAGES) {
            val root = try {
                http.get(source, "https://api.redgifs.com/v2/creators/search?order=trending&count=100&page=$page", headers) as? JsonObject
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                println("CATALOG redgifs creators page $page failed: ${e.message}")
                break
            } ?: break
            val items = listOf("items", "creators", "users").firstNotNullOfOrNull { root[it] as? JsonArray }
            if (items == null) {
                if (!shown) { println("CATALOG redgifs creators: unknown answer ${root.toString().take(300)}"); shown = true }
                break
            }
            if (items.isEmpty()) break
            for (it in items) {
                val o = it as? JsonObject ?: continue
                val name = listOf("username", "name").firstNotNullOfOrNull { k -> o[k]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { n -> n.isNotEmpty() } } ?: continue
                val count = listOf("gifs", "publishedGifs", "gifCount").firstNotNullOfOrNull { k -> o[k]?.jsonPrimitive?.intOrNull } ?: 0
                if (!HardRules.allowsFeed(source, host, name)) continue
                out.putIfAbsent(name.lowercase(), Candidate(source, host, dev.pfeed.source.redgifs.RedgifsAdapter.USER_PREFIX + name, "@$name", FeedKind.PERFORMER, count, drawn = false))
            }
            page++
            kotlinx.coroutines.delay(1_500)
        }
        println("CATALOG redgifs: ${out.size} creators from the directory")
        return out.values.take(limit)
    }

    private companion object {
        const val CREATOR_PAGES = 40
    }
}

/** Philomena boards (Furbooru, Derpibooru…): their tag search, by image count. Entry "host|explicit, tag". */
class PhilomenaDiscovery(override val host: String, private val http: HttpJson, private val minImages: Int = 250) : Discovery {
    override val source = "philomena"

    override suspend fun discover(limit: Int): List<Candidate> {
        val out = ArrayList<Candidate>()
        var page = 1
        while (out.size < limit && page <= 200) {
            val rows = try {
                val root = http.get(source, "https://$host/api/v1/json/search/tags?q=*&sf=images&sd=desc&per_page=50&page=$page")
                (root as? JsonObject)?.get("tags") as? JsonArray
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                println("CATALOG $host tag page $page failed: ${e.message ?: e.javaClass.simpleName}")
                null
            } ?: break
            if (rows.isEmpty()) break
            var smallest = Int.MAX_VALUE
            for (r in rows) {
                val o = r as? JsonObject ?: continue
                val name = o["name"]?.jsonPrimitive?.contentOrNull?.trim() ?: continue
                val images = o["images"]?.jsonPrimitive?.intOrNull ?: 0
                smallest = minOf(smallest, images)
                val category = o["category"]?.jsonPrimitive?.contentOrNull
                val kind = when (category) {
                    "rating", "error", "spoiler", "content-official", "content-fanmade" -> null
                    "origin" -> FeedKind.ARTIST
                    "character", "oc" -> FeedKind.CHARACTER
                    "species", "body-type" -> FeedKind.TAG
                    else -> FeedKind.TAG
                } ?: continue
                if (images < minImages || name.contains(':') || name.length > 80) continue
                if (!HardRules.allowsFeed(source, host, name)) continue
                out += Candidate(source, host, "$host|explicit, $name", name, kind, images, drawn = true)
                if (out.size >= limit) break
            }
            if (smallest < minImages) break
            page++
            delay(700)
        }
        return out
    }
}


/**
 * Fediverse hashtag timelines (media posts only) on one server: the app's own tags plus the tube
 * sites' tag and category names written as hashtags. Entry = a MastodonFeed, as the app stores it.
 */
class MastodonDiscovery(override val host: String, private val json: kotlinx.serialization.json.Json, private val tags: List<String>) : Discovery {
    override val source = dev.pfeed.source.parse.MastodonParser.SOURCE_ID

    override suspend fun discover(limit: Int): List<Candidate> = tags.asSequence()
        .map { it.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), "") }
        .filter { it.length >= 3 && HardRules.allowsFeed(source, host, it) }
        .distinct()
        .take(limit)
        .map { tag ->
            val entry = json.encodeToString(dev.pfeed.data.settings.MastodonFeed.serializer(), dev.pfeed.data.settings.MastodonFeed(host, tag))
            Candidate(source, host, entry, "#$tag", FeedKind.TAG, 0, drawn = false)
        }.toList()
}


/**
 * nhentai's tag directory (tags, artists, parodies, characters, groups), most-used first: each is a
 * search sorted newest first, as NhentaiAdapter reads it ("tag:big-breasts|date").
 */
class NhentaiDiscovery(private val http: HttpJson, private val minCount: Int = 40) : Discovery {
    override val source = dev.pfeed.source.nhentai.NhentaiAdapter.SOURCE_ID
    override val host = "nhentai.net"

    override suspend fun discover(limit: Int): List<Candidate> {
        val types = listOf("tag" to FeedKind.TAG, "artist" to FeedKind.ARTIST, "parody" to FeedKind.FRANCHISE, "character" to FeedKind.CHARACTER, "group" to FeedKind.ARTIST)
        val perType = limit / types.size + 1
        val out = ArrayList<Candidate>()
        for ((type, kind) in types) {
            var page = 1
            var got = 0
            while (got < perType && page <= 60) {
                val rows = try {
                    (http.get(source, "https://nhentai.net/api/v2/tags/$type?page=$page&sort=popular") as? JsonObject)?.get("result") as? JsonArray
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    println("CATALOG nhentai $type page $page failed: ${e.message}")
                    null
                } ?: break
                if (rows.isEmpty()) break
                var low = false
                for (r in rows) {
                    val o = r as? JsonObject ?: continue
                    val name = o["name"]?.jsonPrimitive?.contentOrNull?.trim() ?: continue
                    val slug = o["slug"]?.jsonPrimitive?.contentOrNull?.trim() ?: continue
                    val count = o["count"]?.jsonPrimitive?.intOrNull ?: 0
                    if (count < minCount) { low = true; continue }
                    if (!HardRules.allowsFeed(source, host, name) || !dev.pfeed.domain.filter.MinorsFilter.allowsText(name)) continue
                    out += Candidate(source, host, "$type:$slug|date", name, kind, count, drawn = true)
                    got++
                }
                if (low) break
                page++
                kotlinx.coroutines.delay(1_200)
            }
        }
        return out.sortedByDescending { it.siteCount }.take(limit)
    }
}
