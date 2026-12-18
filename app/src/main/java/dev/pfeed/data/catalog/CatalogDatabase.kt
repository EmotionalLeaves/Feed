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
    entities = [CatalogFeedEntity::class, CatalogFts::class, CatalogCategoryEntity::class, CatalogMetaEntity::class, FeedPrefEntity::class],
    version = 3,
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
 * Which feeds are in which category: (category code, score, feed rowid), ordered that way, so a
 * category page is a walk down one stretch of the table. Kept outside Room's entities because it's a
 * WITHOUT ROWID table (a third the size of an ordinary one); it comes ready-built in the download.
 * The category code is catalog_category's rowid.
 */
object CatalogCatTable {
    const val DDL = "CREATE TABLE IF NOT EXISTS catalog_cat (cat INTEGER NOT NULL, score REAL NOT NULL, feed INTEGER NOT NULL, PRIMARY KEY (cat, score, feed)) WITHOUT ROWID"
}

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
    /** false: from a site GitHub can't reach, not checked yet (the app checks it on first open). */
    val verified: Boolean,
    val pref: Int?,
)

private const val VISIBLE = "(p.state IS NULL OR p.state != 3) AND (s.state IS NULL OR s.state != 3)"

/** Category pages, as raw queries over [CatalogCatTable] (Room doesn't know that table). */
object CategoryPages {
    private const val SELECT = """SELECT f.id, f.source, f.host, f.name, f.kind, f.categories, f.items, f.site_count, f.newest, f.score, f.thumb, f.verified, p.state AS pref
        FROM catalog_cat c
        JOIN catalog_feed f ON f.rowid = c.feed
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        WHERE c.cat = (SELECT rowid FROM catalog_category WHERE id = ?) AND $VISIBLE """

    fun popular(category: String, limit: Int, offset: Int) =
        androidx.sqlite.db.SimpleSQLiteQuery("$SELECT ORDER BY c.score DESC LIMIT ? OFFSET ?", arrayOf(category, limit, offset))
    fun fresh(category: String, limit: Int, offset: Int) =
        androidx.sqlite.db.SimpleSQLiteQuery("$SELECT ORDER BY f.newest DESC LIMIT ? OFFSET ?", arrayOf(category, limit, offset))
    fun reliable(category: String, limit: Int, offset: Int) =
        androidx.sqlite.db.SimpleSQLiteQuery("$SELECT ORDER BY f.ok_streak DESC, c.score DESC LIMIT ? OFFSET ?", arrayOf(category, limit, offset))
}

@Dao
interface CatalogDao {
    @Query("SELECT v FROM catalog_meta WHERE k = :k")
    suspend fun meta(k: String): String?

    @Upsert
    suspend fun putMeta(row: CatalogMetaEntity)

    @Query("SELECT COUNT(*) FROM catalog_feed")
    suspend fun count(): Int

    /** Whether there's any feed at all: one row read, not a count of half a million. */
    @Query("SELECT EXISTS(SELECT 1 FROM catalog_feed LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT COUNT(*) FROM catalog_feed")
    fun countFlow(): Flow<Int>

    /** Every feed in the catalog and how many sites they come from, for Settings. */
    @Query("SELECT COUNT(*) AS feeds, COUNT(DISTINCT host) AS sites FROM catalog_feed")
    fun totals(): Flow<CatalogTotals>

    @Query("SELECT * FROM catalog_category WHERE parent IS NULL ORDER BY feeds DESC")
    fun tops(): Flow<List<CatalogCategoryEntity>>

    @Query("SELECT * FROM catalog_category WHERE parent = :top AND feeds > 0 ORDER BY feeds DESC")
    fun subs(top: String): Flow<List<CatalogCategoryEntity>>

    /** The best feeds overall (row order is score order): what a search with no match at all shows. */
    @Query(
        """SELECT f.id, f.source, f.host, f.name, f.kind, f.categories, f.items, f.site_count, f.newest, f.score, f.thumb, f.verified, p.state AS pref
        FROM catalog_feed f
        LEFT JOIN feed_pref p ON p.target = f.id
        WHERE (p.state IS NULL OR p.state != 3) AND f.verified = 1
        ORDER BY f.rowid LIMIT :limit OFFSET :offset""",
    )
    suspend fun top(limit: Int, offset: Int): List<CatalogRow>

    /** A category page ([CategoryPages]). */
    @androidx.room.RawQuery(observedEntities = [CatalogFeedEntity::class])
    suspend fun page(query: androidx.sqlite.db.SupportSQLiteQuery): List<CatalogRow>

    /**
     * Full-text search over names, sites and categories ([match] is an FTS query), best first: the
     * catalog file is written best-scored first, so row order is score order and the search can stop
     * after a page instead of sorting every match.
     */
    @Query(
        """SELECT f.id, f.source, f.host, f.name, f.kind, f.categories, f.items, f.site_count, f.newest, f.score, f.thumb, f.verified, p.state AS pref
        FROM catalog_fts
        JOIN catalog_feed f ON f.rowid = catalog_fts.rowid
        LEFT JOIN feed_pref p ON p.target = f.id
        LEFT JOIN feed_pref s ON s.target = 'source:' || f.source || '|' || f.host
        WHERE catalog_fts MATCH :match
          AND (p.state IS NULL OR p.state != 3) AND (s.state IS NULL OR s.state != 3)
        ORDER BY catalog_fts.rowid
        LIMIT :limit OFFSET :offset""",
    )
    suspend fun search(match: String, limit: Int, offset: Int): List<CatalogRow>

    /** How many catalog feeds match [match], counted up to [cap]. */
    @Query("SELECT COUNT(*) FROM (SELECT rowid FROM catalog_fts WHERE catalog_fts MATCH :match LIMIT :cap)")
    suspend fun countMatching(match: String, cap: Int): Int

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
        ORDER BY catalog_fts.rowid LIMIT :limit""",
    )
    suspend fun matchingOf(source: String, match: String, skipHosts: List<String>, limit: Int): List<String>

    @Upsert
    suspend fun upsertFeeds(rows: List<CatalogFeedEntity>)

    @Query("DELETE FROM catalog_feed WHERE id IN (:ids)")
    suspend fun deleteFeeds(ids: List<String>)



    @Query("SELECT state FROM feed_pref WHERE target = :target")
    suspend fun pref(target: String): Int?

    @Upsert
    suspend fun setPref(row: FeedPrefEntity)

    @Query("DELETE FROM feed_pref WHERE target = :target")
    suspend fun clearPref(target: String)

    @Query("SELECT * FROM feed_pref")
    fun prefs(): Flow<List<FeedPrefEntity>>
}

/** How big the installed catalog is. */
data class CatalogTotals(val feeds: Int, val sites: Int)
