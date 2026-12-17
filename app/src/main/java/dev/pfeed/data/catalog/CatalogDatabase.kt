package dev.pfeed.data.catalog

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import dev.pfeed.domain.catalog.CatalogFeed
import kotlinx.coroutines.flow.Flow

/**
 * The feed catalog on the phone: its own database (encrypted like the main one), so a full catalog
 * download replaces its rows without touching the library, and 250,000 rows never have to fit in
 * memory. Everything is read a page at a time.
 */
@Database(
    entities = [CatalogFeedEntity::class, CatalogFts::class, FeedCategoryEntity::class, CatalogCategoryEntity::class, CatalogMetaEntity::class, FeedPrefEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
}

@Entity(
    tableName = "catalog_feed",
    indices = [Index("score"), Index("newest"), Index("source", "host"), Index("ok_streak")],
)
data class CatalogFeedEntity(
    @PrimaryKey val id: String,
    val source: String,
    val host: String,
    val entry: String,
    val name: String,
    val kind: String,
    /** Comma-separated subcategory ids, with a leading and trailing comma (",acts/anal,looks/asian,") for LIKE. */
    val categories: String,
    val items: Int,
    @ColumnInfo(name = "site_count") val siteCount: Int,
    val newest: Long,
    val checked: Long,
    @ColumnInfo(name = "ok_streak") val okStreak: Int,
    val score: Double,
    val thumb: String?,
    val verified: Boolean,
) {
    fun toModel() = CatalogFeed(
        id = id, source = source, host = host, entry = entry, name = name, kind = kind,
        categories = categories.split(',').filter { it.isNotEmpty() }, items = items, siteCount = siteCount,
        newest = newest, checked = checked, okStreak = okStreak, score = score, thumb = thumb, verified = verified,
    )

    companion object {
        fun of(f: CatalogFeed) = CatalogFeedEntity(
            id = f.id, source = f.source, host = f.host, entry = f.entry, name = f.name, kind = f.kind,
            categories = "," + f.categories.joinToString(",") + ",", items = f.items, siteCount = f.siteCount,
            newest = f.newest, checked = f.checked, okStreak = f.okStreak, score = f.score, thumb = f.thumb,
            verified = f.verified,
        )
    }
}

/** Full-text index over names, sites and categories, kept in step with catalog_feed by Room's triggers. */
@Fts4(contentEntity = CatalogFeedEntity::class)
@Entity(tableName = "catalog_fts")
data class CatalogFts(
    val name: String,
    val host: String,
    val categories: String,
)

/**
 * Which feeds are in which category (subcategories and their top category both), with the sort keys
 * copied in, so a category page is an index walk however big the catalog gets.
 */
@Entity(
    tableName = "catalog_feed_category",
    primaryKeys = ["cat", "id"],
    // Built on the phone after a download (it's most of the catalog's size). Popular is an index walk;
    // fresh and reliable sort a category's rows in memory, which stays fast even for big categories.
    indices = [Index("cat", "score"), Index("id")],
)
data class FeedCategoryEntity(
    val cat: String,
    val id: String,
    val score: Double,
    val newest: Long,
    @ColumnInfo(name = "ok_streak") val okStreak: Int,
)

@Entity(tableName = "catalog_category")
data class CatalogCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parent: String?,
    val feeds: Int,
)

@Entity(tableName = "catalog_meta")
data class CatalogMetaEntity(
    @PrimaryKey val k: String,
    val v: String,
)

/**
 * What you chose for a feed or a whole source. [target] is a feed id, or "source:<source>|<host>".
 * Lives beside the catalog but is never replaced by a catalog download, so it survives updates.
 */
@Entity(tableName = "feed_pref")
data class FeedPrefEntity(
    @PrimaryKey val target: String,
    /** [FeedPref] code. */
    val state: Int,
    val at: Long,
)

enum class FeedPref(val code: Int) {
    FOLLOW(1), MUTE(2), HIDE(3);

    companion object {
        fun of(code: Int): FeedPref? = entries.firstOrNull { it.code == code }
        fun sourceTarget(source: String, host: String) = "source:$source|$host"
    }
}

/** A feed row as lists show it (no entry string: that's read only when a feed is opened). */
data class CatalogRow(
    val id: String,
    val source: String,
    val host: String,
    val name: String,
    val kind: String,
    val categories: String,
    val items: Int,
    @ColumnInfo(name = "site_count") val siteCount: Int,
    val newest: Long,
    val score: Double,
    val thumb: String?,
    val pref: Int?,
)

private const val PAGE_SELECT = """SELECT f.id, f.source, f.host, f.name, f.kind, f.categories, f.items, f.site_count, f.newest, f.score, f.thumb, p.state AS pref
        FROM catalog_feed_category c
        JOIN catalog_feed f ON f.id = c.id
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        """
private const val VISIBLE = "(p.state IS NULL OR p.state != 3) AND (s.state IS NULL OR s.state != 3)"

@Dao
interface CatalogDao {
    @Query("SELECT v FROM catalog_meta WHERE k = :k")
    suspend fun meta(k: String): String?

    @Upsert
    suspend fun putMeta(row: CatalogMetaEntity)

    @Query("SELECT COUNT(*) FROM catalog_feed")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM catalog_feed")
    fun countFlow(): Flow<Int>

    @Query("SELECT * FROM catalog_category WHERE parent IS NULL ORDER BY feeds DESC")
    fun tops(): Flow<List<CatalogCategoryEntity>>

    @Query("SELECT * FROM catalog_category WHERE parent = :top AND feeds > 0 ORDER BY feeds DESC")
    fun subs(top: String): Flow<List<CatalogCategoryEntity>>

    /** One page of a category (top or sub), by score; hidden feeds and hidden sources left out. */
    @Query(PAGE_SELECT + """WHERE c.cat = :category AND $VISIBLE ORDER BY c.score DESC LIMIT :limit OFFSET :offset""")
    suspend fun popular(category: String, limit: Int, offset: Int): List<CatalogRow>

    /** The same, freshest first (newest item). */
    @Query(PAGE_SELECT + """WHERE c.cat = :category AND $VISIBLE ORDER BY c.newest DESC, c.id LIMIT :limit OFFSET :offset""")
    suspend fun fresh(category: String, limit: Int, offset: Int): List<CatalogRow>

    /** The same, most reliable first (checks passed in a row, then score). */
    @Query(PAGE_SELECT + """WHERE c.cat = :category AND $VISIBLE ORDER BY c.ok_streak DESC, c.score DESC, c.id LIMIT :limit OFFSET :offset""")
    suspend fun reliable(category: String, limit: Int, offset: Int): List<CatalogRow>

    /**
     * Full-text search over names, sites and categories ([match] is an FTS query), best first: the
     * catalog file is written best-scored first, so row order is score order and the search can stop
     * after a page instead of sorting every match.
     */
    @Query(
        """SELECT f.id, f.source, f.host, f.name, f.kind, f.categories, f.items, f.site_count, f.newest, f.score, f.thumb, p.state AS pref
        FROM catalog_fts
        JOIN catalog_feed f ON f.rowid = catalog_fts.rowid
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        WHERE catalog_fts MATCH :match
          AND (p.state IS NULL OR p.state != 3) AND (s.state IS NULL OR s.state != 3)
        ORDER BY f.rowid
        LIMIT :limit OFFSET :offset""",
    )
    suspend fun search(match: String, limit: Int, offset: Int): List<CatalogRow>

    @Query("SELECT * FROM catalog_feed WHERE id = :id")
    suspend fun feed(id: String): CatalogFeedEntity?

    @Query(
        """SELECT f.* FROM catalog_feed f JOIN feed_pref p ON p.target = f.id AND p.state = 1 ORDER BY p.at DESC""",
    )
    fun followed(): Flow<List<CatalogFeedEntity>>

    /**
     * Feeds of one source for For You: highest score first, hidden and muted (feed or source) left out,
     * and only sources that aren't resting ([skipHosts]).
     */
    @Query(
        """SELECT f.* FROM catalog_feed f
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        WHERE f.source = :source AND (p.state IS NULL OR p.state = 1) AND (s.state IS NULL OR s.state = 1)
          AND f.host NOT IN (:skipHosts)
        ORDER BY f.score DESC LIMIT :limit""",
    )
    suspend fun bestOf(source: String, skipHosts: List<String>, limit: Int): List<CatalogFeedEntity>

    /** Followed feeds of one source (For You takes these first). */
    @Query("SELECT f.* FROM catalog_feed f JOIN feed_pref p ON p.target = f.id AND p.state = 1 WHERE f.source = :source")
    suspend fun followedOf(source: String): List<CatalogFeedEntity>

    /** Entries of one source's feeds matching an FTS query, best first; hidden/muted and resting hosts left out. */
    @Query(
        """SELECT f.entry FROM catalog_fts
        JOIN catalog_feed f ON f.rowid = catalog_fts.rowid
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        WHERE catalog_fts MATCH :match AND f.source = :source AND f.host NOT IN (:skipHosts)
          AND (p.state IS NULL OR p.state = 1) AND (s.state IS NULL OR s.state = 1)
        ORDER BY f.score DESC LIMIT :limit""",
    )
    suspend fun matchingOf(source: String, match: String, skipHosts: List<String>, limit: Int): List<String>

    @Upsert
    suspend fun upsertFeeds(rows: List<CatalogFeedEntity>)

    @Query("DELETE FROM catalog_feed WHERE id IN (:ids)")
    suspend fun deleteFeeds(ids: List<String>)

    @Query("DELETE FROM catalog_feed_category WHERE id IN (:ids)")
    suspend fun deleteFeedCategories(ids: List<String>)

    @Upsert
    suspend fun upsertFeedCategories(rows: List<FeedCategoryEntity>)

    @Query("SELECT state FROM feed_pref WHERE target = :target")
    suspend fun pref(target: String): Int?

    @Upsert
    suspend fun setPref(row: FeedPrefEntity)

    @Query("DELETE FROM feed_pref WHERE target = :target")
    suspend fun clearPref(target: String)

    @Query("SELECT * FROM feed_pref")
    fun prefs(): Flow<List<FeedPrefEntity>>
}
