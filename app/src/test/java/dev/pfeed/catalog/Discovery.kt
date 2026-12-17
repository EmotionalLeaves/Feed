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

    override suspend fun discover(limit: Int): List<Candidate> {
        val out = ArrayList<Candidate>()
        val seen = HashSet<String>()
        var offset = 0
        var step = 0
        var pages = 0
        while (out.size < limit && pages < 400) {
            pages++
            val html = try {
                http.getRaw(source, "https://$host/index.php?page=tags&s=list&sort=desc&order_by=index_count&pid=$offset")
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
            delay(600)
        }
        return out
    }
}
