package dev.pfeed.domain.catalog

import kotlinx.serialization.Serializable

/** One working feed in the catalog. Field names match the app's catalog table. */
@Serializable
data class CatalogFeed(
    val id: String,
    val source: String,
    val host: String,
    val entry: String,
    val name: String,
    val kind: String,
    /** Subcategory ids, comma-separated in the database. */
    val categories: List<String>,
    /** Items the health check got back. */
    val items: Int,
    /** How big the site says the feed is. */
    val siteCount: Int,
    /** Newest item's time, epoch seconds (0: the site gives no dates). */
    val newest: Long,
    /** Last successful check, epoch seconds. */
    val checked: Long,
    /** Successful checks in a row. */
    val okStreak: Int,
    /** 0..1: freshness, size and reliability. */
    val score: Double,
    val thumb: String?,
    /** False for sources CI can't reach (the app checks those itself on first load). */
    val verified: Boolean = true,
)

@Serializable
data class CatalogDelta(
    val fromVersion: Long,
    val toVersion: Long,
    val upserts: List<CatalogFeed>,
    val removes: List<String>,
)

/**
 * The chain of small updates: each catalog build adds one link (what changed since the build before).
 * A phone applies the links from its own version up to [latest]; one that's older than the chain
 * downloads the whole catalog instead.
 */
@Serializable
data class CatalogDeltaManifest(
    val latest: Long,
    val links: List<Link> = emptyList(),
    /** Size of the full download (.xz), 0 when the builder didn't say. */
    val full: Long = 0,
) {
    @Serializable
    data class Link(val from: Long, val to: Long, val file: String, val bytes: Long = 0)

    /** The links from [have] to [latest], in order; null when the chain doesn't reach. */
    fun path(have: Long): List<Link>? {
        val byFrom = links.associateBy { it.from }
        val out = ArrayList<Link>()
        var cur = have
        while (cur < latest) {
            val link = byFrom[cur] ?: return null
            out += link
            cur = link.to
            if (out.size > 500) return null
        }
        return out
    }
}

/** The catalog's download locations (the "catalog" pre-release, rebuilt by catalog.yml). */
object CatalogUrls {
    private const val BASE = "https://github.com/EmotionalLeaves/feed/releases/download/catalog"
    /** Table layout of the downloaded file (CatalogDatabase's version); the builder writes this one. */
    const val SCHEMA = 3
    /** Each layout has its own files, so an older app keeps getting the layout it reads. */
    const val FULL = "$BASE/catalog-v$SCHEMA.db.gz"
    /** The same file as xz (16 MB dictionary): about 45% smaller. The app tries it first. */
    const val FULL_XZ = "$BASE/catalog-v$SCHEMA.db.xz"
    /** Deltas carry feeds, not tables, so every layout shares them. */
    const val DELTA = "$BASE/delta-v2.json.gz"
    const val STATS = "$BASE/stats.json"
    /** The chain of deltas ([CatalogDeltaManifest]); each link's file sits beside it. */
    const val MANIFEST = "$BASE/deltas-v2.json"
    fun asset(name: String) = "$BASE/$name"
    /** The first layout (7.8) used these names; the builder keeps writing them for that version. */
    const val LEGACY_SCHEMA = 1
}
