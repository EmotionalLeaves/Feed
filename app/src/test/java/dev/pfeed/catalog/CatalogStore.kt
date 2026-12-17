package dev.pfeed.catalog

import dev.pfeed.domain.catalog.Taxonomy
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.sql.Connection
import java.sql.DriverManager
import java.util.zip.GZIPOutputStream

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

object CatalogStore {
    /** Bumped when the table layout changes; the app downloads a full catalog when it differs. */
    const val SCHEMA = 1

    fun idOf(source: String, entry: String): String =
        MessageDigest.getInstance("SHA-1").digest("$source|$entry".toByteArray()).take(8).joinToString("") { "%02x".format(it) }

    private fun open(file: File): Connection {
        Class.forName("org.sqlite.JDBC")
        return DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")
    }

    /** The previous build's feeds and version, or empty when there's none. */
    fun read(file: File?): Pair<Long, Map<String, CatalogFeed>> {
        if (file == null || !file.isFile) return 0L to emptyMap()
        open(file).use { c ->
            val version = c.createStatement().executeQuery("SELECT v FROM meta WHERE k = 'version'").use { if (it.next()) it.getString(1).toLong() else 0L }
            val out = HashMap<String, CatalogFeed>()
            c.createStatement().executeQuery(
                "SELECT id, source, host, entry, name, kind, categories, items, site_count, newest, checked, ok_streak, score, thumb, verified FROM feed",
            ).use { r ->
                while (r.next()) {
                    val f = CatalogFeed(
                        id = r.getString(1), source = r.getString(2), host = r.getString(3), entry = r.getString(4),
                        name = r.getString(5), kind = r.getString(6),
                        categories = r.getString(7).split(',').filter { it.isNotEmpty() },
                        items = r.getInt(8), siteCount = r.getInt(9), newest = r.getLong(10), checked = r.getLong(11),
                        okStreak = r.getInt(12), score = r.getDouble(13), thumb = r.getString(14), verified = r.getInt(15) == 1,
                    )
                    out[f.id] = f
                }
            }
            return version to out
        }
    }

    /** Writes the catalog database (and its category table) to [file], replacing it. */
    fun write(file: File, version: Long, feeds: Collection<CatalogFeed>) {
        file.delete()
        open(file).use { c ->
            c.autoCommit = false
            c.createStatement().use { s ->
                s.executeUpdate("PRAGMA page_size = 4096")
                s.executeUpdate("CREATE TABLE meta (k TEXT PRIMARY KEY NOT NULL, v TEXT NOT NULL)")
                s.executeUpdate(
                    """CREATE TABLE feed (
                        id TEXT PRIMARY KEY NOT NULL, source TEXT NOT NULL, host TEXT NOT NULL, entry TEXT NOT NULL,
                        name TEXT NOT NULL, kind TEXT NOT NULL, categories TEXT NOT NULL, items INTEGER NOT NULL,
                        site_count INTEGER NOT NULL, newest INTEGER NOT NULL, checked INTEGER NOT NULL,
                        ok_streak INTEGER NOT NULL, score REAL NOT NULL, thumb TEXT, verified INTEGER NOT NULL)""",
                )
                s.executeUpdate("CREATE TABLE category (id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL, parent TEXT, feeds INTEGER NOT NULL)")
            }
            c.prepareStatement("INSERT INTO meta VALUES (?, ?)").use { p ->
                for ((k, v) in listOf("version" to version.toString(), "schema" to SCHEMA.toString(), "feeds" to feeds.size.toString())) {
                    p.setString(1, k); p.setString(2, v); p.addBatch()
                }
                p.executeBatch()
            }
            c.prepareStatement("INSERT INTO feed VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)").use { p ->
                for (f in feeds) {
                    p.setString(1, f.id); p.setString(2, f.source); p.setString(3, f.host); p.setString(4, f.entry)
                    p.setString(5, f.name); p.setString(6, f.kind); p.setString(7, f.categories.joinToString(","))
                    p.setInt(8, f.items); p.setInt(9, f.siteCount); p.setLong(10, f.newest); p.setLong(11, f.checked)
                    p.setInt(12, f.okStreak); p.setDouble(13, f.score); p.setString(14, f.thumb); p.setInt(15, if (f.verified) 1 else 0)
                    p.addBatch()
                }
                p.executeBatch()
            }
            val perCategory = HashMap<String, Int>()
            for (f in feeds) for (cat in f.categories) {
                perCategory[cat] = (perCategory[cat] ?: 0) + 1
                Taxonomy.byId(cat)?.parent?.let { top -> perCategory[top] = (perCategory[top] ?: 0) + 1 }
            }
            c.prepareStatement("INSERT INTO category VALUES (?, ?, ?, ?)").use { p ->
                for (cat in Taxonomy.all) {
                    p.setString(1, cat.id); p.setString(2, cat.name); p.setString(3, cat.parent); p.setInt(4, perCategory[cat.id] ?: 0)
                    p.addBatch()
                }
                p.executeBatch()
            }
            c.commit()
            c.autoCommit = true
            c.createStatement().use { it.executeUpdate("VACUUM") }
        }
    }

    fun gzip(src: File, dst: File) {
        GZIPOutputStream(dst.outputStream().buffered(), 1 shl 16).use { out -> src.inputStream().use { it.copyTo(out) } }
    }

    fun writeDelta(dst: File, json: Json, delta: CatalogDelta) {
        GZIPOutputStream(dst.outputStream().buffered()).use { it.write(json.encodeToString(CatalogDelta.serializer(), delta).toByteArray()) }
    }

    /** What changed between two builds: new or changed feeds, and the ids that went. */
    fun delta(fromVersion: Long, toVersion: Long, before: Map<String, CatalogFeed>, after: Map<String, CatalogFeed>): CatalogDelta =
        CatalogDelta(
            fromVersion = fromVersion,
            toVersion = toVersion,
            upserts = after.values.filter { before[it.id] != it },
            removes = before.keys.filter { it !in after },
        )
}
