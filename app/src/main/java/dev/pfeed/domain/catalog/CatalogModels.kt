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

/** The catalog's download locations (the "catalog" pre-release, rebuilt by catalog.yml). */
object CatalogUrls {
    private const val BASE = "https://github.com/EmotionalLeaves/feed/releases/download/catalog"
    const val FULL = "$BASE/catalog.db.gz"
    const val DELTA = "$BASE/delta.json.gz"
    const val STATS = "$BASE/stats.json"
    /** Table layout of the downloaded file; must match the builder's CatalogStore.SCHEMA. */
    const val SCHEMA = 1
}
