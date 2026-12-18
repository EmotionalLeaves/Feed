package dev.pfeed.catalog

import dev.pfeed.domain.catalog.CatalogDelta
import dev.pfeed.domain.catalog.CatalogFeed
import dev.pfeed.domain.catalog.Taxonomy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.security.MessageDigest
import java.sql.Connection
import java.sql.DriverManager
import java.util.zip.GZIPOutputStream

object CatalogStore {
    /** The app's catalog database version (CatalogDatabase): the layout this builder writes. */
    const val SCHEMA = dev.pfeed.domain.catalog.CatalogUrls.SCHEMA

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
            val tables = c.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type = 'table'").use { r ->
                buildSet { while (r.next()) add(r.getString(1)) }
            }
            // Builds before the app's table layout wrote "meta"/"feed"; since then "catalog_meta"/"catalog_feed".
            val (meta, feed) = if ("catalog_feed" in tables) "catalog_meta" to "catalog_feed" else "meta" to "feed"
            val version = c.createStatement().executeQuery("SELECT v FROM $meta WHERE k = 'version'").use { if (it.next()) it.getString(1).toLong() else 0L }
            val out = HashMap<String, CatalogFeed>()
            c.createStatement().executeQuery(
                "SELECT id, source, host, entry, name, kind, categories, items, site_count, newest, checked, ok_streak, score, thumb, verified FROM $feed",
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

    /**
     * The app's catalog table layout, read from Room's exported schema (app/schemas), so the file the
     * builder writes is exactly the database the app opens: same tables, indexes, full-text triggers
     * and identity hash. The phone just swaps the file in.
     */
    private fun schemaStatements(schema: Int): List<String> {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/schemas/dev.pfeed.data.catalog.CatalogDatabase/$schema.json") to File(it, "schemas/dev.pfeed.data.catalog.CatalogDatabase/$schema.json") }
            .flatMap { sequenceOf(it.first, it.second) }
            .firstOrNull { it.isFile } ?: error("Catalog schema $schema.json not found (compile the app first)")
        val db = Json.parseToJsonElement(root.readText()).jsonObject["database"]!!.jsonObject
        val out = ArrayList<String>()
        for (e in db["entities"]!!.jsonArray) {
            val o = e.jsonObject
            val table = o["tableName"]!!.jsonPrimitive.content
            out += o["createSql"]!!.jsonPrimitive.content.replace("\${TABLE_NAME}", table)
            o["indices"]?.jsonArray?.forEach { i -> out += i.jsonObject["createSql"]!!.jsonPrimitive.content.replace("\${TABLE_NAME}", table) }
            o["contentSyncTriggers"]?.jsonArray?.forEach { t -> out += t.jsonPrimitive.content }
        }
        db["setupQueries"]!!.jsonArray.forEach { out += it.jsonPrimitive.content }
        return out
    }

    /**
     * Writes the catalog database to [file] in the app's layout [schema], replacing it. The current
     * layout ships the feeds only ([light]): the phone builds the search and category indexes after
     * the download, which keeps the file a fraction of the size. The first layout (7.8) expects them
     * in the file.
     */
    fun write(file: File, version: Long, feeds: Collection<CatalogFeed>, schema: Int = SCHEMA, light: Boolean = true) {
        file.delete()
        val statements = schemaStatements(schema)
        val triggers = statements.filter { it.startsWith("CREATE TRIGGER") }
        val sorted = feeds.sortedByDescending { it.score }
        open(file).use { c ->
            c.createStatement().use { s ->
                s.executeUpdate("PRAGMA page_size = 4096")
                s.executeUpdate("PRAGMA user_version = $schema")
            }
            c.autoCommit = false
            // Light: the full-text triggers come after the rows, so the search index stays empty.
            c.createStatement().use { s -> for (sql in statements) if (!light || sql !in triggers) s.executeUpdate(sql) }
            c.prepareStatement("INSERT INTO catalog_meta (k, v) VALUES (?, ?)").use { p ->
                for ((k, v) in listOf("version" to version.toString(), "schema" to SCHEMA.toString(), "feeds" to feeds.size.toString())) {
                    p.setString(1, k); p.setString(2, v); p.addBatch()
                }
                p.executeBatch()
            }
            c.prepareStatement(
                "INSERT INTO catalog_feed (id, source, host, entry, name, kind, categories, items, site_count, newest, checked, ok_streak, score, thumb, verified) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            ).use { p ->
                // Best-scored first: row order is score order, so the app's search can stop after a page.
                for (f in sorted) {
                    p.setString(1, f.id); p.setString(2, f.source); p.setString(3, f.host); p.setString(4, f.entry)
                    p.setString(5, f.name); p.setString(6, f.kind); p.setString(7, "," + f.categories.joinToString(",") + ",")
                    p.setInt(8, f.items); p.setInt(9, f.siteCount); p.setLong(10, f.newest); p.setLong(11, f.checked)
                    p.setInt(12, f.okStreak); p.setDouble(13, f.score); p.setString(14, if (light) null else f.thumb); p.setInt(15, if (f.verified) 1 else 0)
                    p.addBatch()
                }
                p.executeBatch()
            }
            val perCategory = HashMap<String, Int>()
            // Layout 3 and on: the compact category table, built here (code = catalog_category's rowid,
            // which is Taxonomy order; feed = catalog_feed's rowid, which is this insert order).
            if (schema >= 3) {
                c.createStatement().use { it.executeUpdate(dev.pfeed.data.catalog.CatalogCatTable.DDL) }
                val code = Taxonomy.all.withIndex().associate { (i, cat) -> cat.id to (i + 1).toLong() }
                c.prepareStatement("INSERT OR IGNORE INTO catalog_cat (cat, score, feed) VALUES (?, ?, ?)").use { p ->
                    sorted.forEachIndexed { i, f ->
                        val cats = (f.categories + f.categories.mapNotNull { Taxonomy.byId(it)?.parent }).toSet()
                        for (cat in cats) {
                            val k = code[cat] ?: continue
                            p.setLong(1, k); p.setDouble(2, f.score); p.setLong(3, (i + 1).toLong())
                            p.addBatch()
                        }
                    }
                    p.executeBatch()
                }
            }
            if (schema == 2 || !light) c.prepareStatement("INSERT OR IGNORE INTO catalog_feed_category (cat, id, score, newest, ok_streak) VALUES (?, ?, ?, ?, ?)").use { p ->
                for (f in feeds) {
                    val cats = (f.categories + f.categories.mapNotNull { Taxonomy.byId(it)?.parent }).toSet()
                    for (cat in cats) {
                        if (light) continue
                        p.setString(1, cat); p.setString(2, f.id); p.setDouble(3, f.score); p.setLong(4, f.newest); p.setInt(5, f.okStreak)
                        p.addBatch()
                    }
                }
                if (!light) p.executeBatch()
            }
            for (f in feeds) for (cat in (f.categories + f.categories.mapNotNull { Taxonomy.byId(it)?.parent }).toSet()) perCategory[cat] = (perCategory[cat] ?: 0) + 1
            c.prepareStatement("INSERT INTO catalog_category (id, name, parent, feeds) VALUES (?, ?, ?, ?)").use { p ->
                for (cat in Taxonomy.all) {
                    p.setString(1, cat.id); p.setString(2, cat.name); p.setString(3, cat.parent); p.setInt(4, perCategory[cat.id] ?: 0)
                    p.addBatch()
                }
                p.executeBatch()
            }
            if (light) c.createStatement().use { s -> for (t in triggers) s.executeUpdate(t) }
            c.commit()
            c.autoCommit = true
            c.createStatement().use { it.executeUpdate("VACUUM") }
        }
    }

    fun gzip(src: File, dst: File) {
        val out = object : GZIPOutputStream(dst.outputStream().buffered(), 1 shl 16) {
            init { def.setLevel(java.util.zip.Deflater.BEST_COMPRESSION) }
        }
        out.use { o -> src.inputStream().use { it.copyTo(o) } }
    }

    fun writeDelta(dst: File, json: Json, delta: CatalogDelta) {
        GZIPOutputStream(dst.outputStream().buffered()).use { it.write(json.encodeToString(CatalogDelta.serializer(), delta).toByteArray()) }
    }

    /** What changed between two builds: new or changed feeds, and the ids that went. */
    /**
     * Whether a phone would see any difference: a re-check that only moves the check time, the
     * streak, the item count, or the score or newest post a little isn't sent in the delta (every
     * build re-checks tens of thousands of feeds; sending each made every delta megabytes).
     */
    fun sameToThePhone(b: CatalogFeed, a: CatalogFeed): Boolean =
        b.source == a.source && b.host == a.host && b.entry == a.entry && b.name == a.name && b.kind == a.kind &&
            b.categories == a.categories && b.thumb == a.thumb && b.verified == a.verified && b.siteCount == a.siteCount &&
            kotlin.math.abs(b.score - a.score) < 0.03 && kotlin.math.abs(b.newest - a.newest) < 3 * 86_400

    fun delta(fromVersion: Long, toVersion: Long, before: Map<String, CatalogFeed>, after: Map<String, CatalogFeed>): CatalogDelta =
        CatalogDelta(
            fromVersion = fromVersion,
            toVersion = toVersion,
            upserts = after.values.filter { a -> before[a.id]?.let { b -> !sameToThePhone(b, a) } ?: true },
            removes = before.keys.filter { it !in after },
        )
}
