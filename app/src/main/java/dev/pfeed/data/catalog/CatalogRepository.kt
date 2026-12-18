package dev.pfeed.data.catalog

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.pfeed.data.db.KvDao
import dev.pfeed.data.db.KvEntity
import dev.pfeed.domain.catalog.CatalogDelta
import dev.pfeed.domain.catalog.CatalogUrls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The feed catalog on the phone: downloads it (with progress) the first time, then keeps it current
 * with small deltas. The catalog file is built on CI in exactly this app's table layout, so a full
 * download just swaps the file in. Works offline with whatever catalog it already has.
 *
 * Your follow / mute / hide choices live in the main (encrypted) database and are mirrored into the
 * catalog's feed_pref table after every swap, so they survive every catalog update.
 */
@Singleton
class CatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val http: OkHttpClient,
    private val json: Json,
    private val kv: KvDao,
) {
    sealed interface Sync {
        data object Idle : Sync
        data class Downloading(val bytes: Long, val total: Long) : Sync
        data object Installing : Sync
        data class Done(val feeds: Int) : Sync
        data class Failed(val reason: String) : Sync
    }

    private val _sync = MutableStateFlow<Sync>(Sync.Idle)
    val sync: StateFlow<Sync> = _sync

    /** Bumps every time the database is swapped, so open screens query again. */
    private val _generation = MutableStateFlow(0)
    val generation: StateFlow<Int> = _generation

    private val lock = Mutex()
    @Volatile private var db: CatalogDatabase? = null

    private fun dbFile(): File = context.getDatabasePath(DB_NAME)

    private fun open(): CatalogDatabase = Room.databaseBuilder(context, CatalogDatabase::class.java, DB_NAME)
        // A file that doesn't match this version's layout is simply replaced by the next download.
        .fallbackToDestructiveMigration(dropAllTables = true)
        // The category table isn't one of Room's: make sure it's there (a downloaded file has it built).
        .addCallback(object : androidx.room.RoomDatabase.Callback() {
            override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(CatalogCatTable.DDL)
                // How this SQLite reads FTS queries: with parentheses (enhanced) or without (standard).
                runCatching {
                    db.query("PRAGMA compile_options").use { c ->
                        var enhanced = false
                        while (c.moveToNext()) if (c.getString(0) == "ENABLE_FTS3_PARENTHESIS") enhanced = true
                        dev.pfeed.domain.catalog.CatalogFeeds.parenthesized = enhanced
                    }
                }
                // Every word in the search index, for typo correction (TEMP: never written to the file).
                runCatching { db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS temp.catalog_terms USING fts4aux(main, catalog_fts)") }
            }
        })
        .build()

    /** The catalog's DAO (opening the database on first use). */
    fun dao(): CatalogDao = (db ?: synchronized(this) { db ?: open().also { db = it } }).catalogDao()

    /** Whether [word] (a whole word) is anywhere in the catalog's search index. */
    suspend fun hasWord(word: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            dao(); db!!.openHelper.readableDatabase.query("SELECT 1 FROM catalog_fts WHERE catalog_fts MATCH ? LIMIT 1", arrayOf(word)).use { it.moveToFirst() }
        }.getOrDefault(true)
    }

    /**
     * The catalog word closest to [word] (a typo's likely meaning): among indexed words with the same
     * first letter and a similar length, the nearest by edit distance, the most used on a tie. Null
     * when none is close.
     */
    suspend fun closestWord(word: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            dao()
            val w = word.lowercase()
            val first = w.first()
            val candidates = ArrayList<Pair<String, Int>>()
            db!!.openHelper.readableDatabase.query(
                "SELECT term, documents FROM temp.catalog_terms WHERE col = '*' AND term >= ? AND term < ? AND length(term) BETWEEN ? AND ? ORDER BY documents DESC LIMIT 4000",
                arrayOf(first.toString(), (first + 1).toString(), w.length - 2, w.length + 2),
            ).use { c -> while (c.moveToNext()) candidates += c.getString(0) to c.getInt(1) }
            val limit = if (w.length <= 5) 1 else 2
            candidates.asSequence()
                .map { (t, docs) -> Triple(t, dev.pfeed.domain.search.QueryPlan.distance(w, t, limit), docs) }
                .filter { it.second in 1..limit }
                .minWithOrNull(compareBy({ it.second }, { -it.third }))?.first
        }.getOrNull()
    }

    suspend fun version(): Long = withContext(Dispatchers.IO) { runCatching { dao().meta("version")?.toLong() }.getOrNull() ?: 0L }

    suspend fun feedCount(): Int = withContext(Dispatchers.IO) { runCatching { dao().count() }.getOrDefault(0) }

    /** First launch: the whole catalog, unless one is already installed. */
    suspend fun ensureInstalled(): Boolean = if (installed()) true else lock.withLock {
        // Checked again under the lock: two callers at launch would otherwise both download it.
        if (installed()) true else downloadFullLocked()
    }

    /** Any catalog at all (cheap: one row, not a count; runs at every launch). */
    private suspend fun installed(): Boolean = withContext(Dispatchers.IO) { runCatching { dao().hasAny() }.getOrDefault(false) }

    @Volatile private var lastRefreshAt = 0L

    /**
     * Brings the catalog up to the latest build: the chain of small updates from this phone's version,
     * one after another. Only when the phone is older than the chain (or has no catalog) is the whole
     * file downloaded, and then only if [allowFull] (on Wi-Fi, or with no catalog at all).
     */
    suspend fun refresh(allowFull: Boolean = true): Boolean = lock.withLock {
        lastRefreshAt = System.currentTimeMillis()
        val have = version()
        if (have == 0L) return@withLock downloadFullLocked()
        val manifest = runCatching { fetchManifest() }.getOrNull()
        if (manifest == null) {
            // No chain published yet: the single latest delta, as before.
            val delta = runCatching { fetchDelta(CatalogUrls.DELTA) }.getOrElse { return@withLock false }
            return@withLock when {
                delta.toVersion <= have -> true
                delta.fromVersion == have -> applyDelta(delta)
                allowFull -> downloadFullLocked()
                else -> false
            }
        }
        if (manifest.latest <= have) return@withLock true
        // Away for a while: when the updates add up to more than the whole catalog, start over.
        val path = manifest.path(have)
        if (allowFull && path != null && manifest.full > 0 && path.sumOf { it.bytes } > manifest.full) {
            dev.pfeed.CrashLog.note("catalog", "${path.size} updates outweigh the full download: downloading it instead")
            return@withLock downloadFullLocked()
        }
        val byFrom = manifest.links.associateBy { it.from }
        var cur = have
        var steps = 0
        while (cur < manifest.latest && steps < 200) {
            val link = byFrom[cur] ?: break
            val delta = runCatching { fetchDelta(CatalogUrls.asset(link.file)) }.getOrNull() ?: break
            if (!applyDelta(delta)) break
            cur = delta.toVersion
            steps++
        }
        when {
            cur >= manifest.latest -> true
            allowFull -> downloadFullLocked()
            else -> false
        }
    }

    /** On opening the app: catch up with the latest build (at most every few minutes). */
    suspend fun refreshOnOpen(unmetered: Boolean) {
        if (System.currentTimeMillis() - lastRefreshAt < OPEN_REFRESH_GAP_MS) return
        if (!installed()) ensureInstalled() else refresh(allowFull = unmetered)
    }

    suspend fun downloadFull(): Boolean = lock.withLock { downloadFullLocked() }

    private suspend fun downloadFullLocked(): Boolean = withContext(Dispatchers.IO) {
        val tmpGz = File(context.cacheDir, "catalog-download.db.gz")
        val tmpDb = File(context.cacheDir, "catalog-download.db")
        try {
            _sync.value = Sync.Downloading(0, 0)
            // A big file on a slow connection: no overall time limit, only a stall limit.
            val client = http.newBuilder().callTimeout(0, java.util.concurrent.TimeUnit.SECONDS).readTimeout(60, java.util.concurrent.TimeUnit.SECONDS).build()
            // The smaller .xz first; the .gz if this release has no .xz yet.
            var xz = true
            var resp = client.newCall(Request.Builder().url(CatalogUrls.FULL_XZ).build()).execute()
            if (resp.code == 404) {
                resp.close()
                xz = false
                resp = client.newCall(Request.Builder().url(CatalogUrls.FULL).build()).execute()
            }
            resp.use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                val body = resp.body ?: throw IOException("empty answer")
                val total = body.contentLength()
                var read = 0L
                body.byteStream().use { input ->
                    tmpGz.outputStream().buffered().use { out ->
                        val buf = ByteArray(1 shl 16)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            read += n
                            _sync.value = Sync.Downloading(read, total)
                        }
                    }
                }
            }
            _sync.value = Sync.Installing
            val packed = tmpGz.inputStream().buffered(1 shl 16)
            val unpacked = if (xz) org.tukaani.xz.XZInputStream(packed) else GZIPInputStream(packed, 1 shl 16)
            unpacked.use { input -> tmpDb.outputStream().buffered(1 shl 16).use { input.copyTo(it, 1 shl 16) } }
            tmpGz.delete()
            if (!looksValid(tmpDb)) throw IOException("the downloaded catalog isn't readable")
            buildSearchIndex(tmpDb)
            swapIn(tmpDb)
            finishInstall()
            mirrorPrefs()
            val n = dao().count()
            _sync.value = Sync.Done(n)
            dev.pfeed.CrashLog.note("catalog", "installed $n feeds")
            true
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            tmpGz.delete(); tmpDb.delete()
            _sync.value = Sync.Failed(e.message ?: e.javaClass.simpleName)
            dev.pfeed.CrashLog.note("catalog", "download failed: ${e.message ?: e.javaClass.simpleName}")
            false
        }
    }

    /**
     * The download carries only the feeds themselves (that keeps it small); the search index and
     * the category index are built here, once per full download. Deltas keep both up to date after.
     */
    /**
     * The download comes with the category table built; only the search index is built here, once
     * per full download (deltas keep it up to date after).
     */
    /**
     * Builds the search index in the downloaded file before it goes live: opened on its own with no
     * journal and no syncing (it's a temporary file; if the app dies, the next start downloads again),
     * which is several times quicker than building it inside the live, journaled database. The
     * download ships the index empty, and a select from it can't tell empty from built, so it's
     * always built here.
     */
    private fun buildSearchIndex(file: File) {
        val started = System.currentTimeMillis()
        android.database.sqlite.SQLiteDatabase.openDatabase(file.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READWRITE).use { d ->
            runCatching { d.rawQuery("PRAGMA journal_mode = OFF", null).use { it.moveToFirst() } }
            runCatching { d.execSQL("PRAGMA synchronous = OFF") }
            runCatching { d.rawQuery("PRAGMA cache_size = -32768", null).use { it.moveToFirst() } }
            d.execSQL("INSERT INTO catalog_fts(catalog_fts) VALUES('rebuild')")
        }
        val ms = System.currentTimeMillis() - started
        dev.pfeed.CrashLog.note("catalog", "search index built in $ms ms")
        if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog indexes built in $ms ms (search index only, before going live; categories come built)")
    }

    private fun finishInstall() {
        // Open the new catalog now, so the first screen that reads it doesn't wait for that.
        synchronized(this) { db ?: open().also { db = it } }
    }

    /** A real SQLite file of this layout version, with feeds in it. */
    private fun looksValid(file: File): Boolean = runCatching {
        android.database.sqlite.SQLiteDatabase.openDatabase(file.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY).use { d ->
            d.version == CatalogUrls.SCHEMA &&
                d.rawQuery("SELECT COUNT(*) FROM catalog_feed", null).use { it.moveToFirst() && it.getInt(0) > 0 } &&
                d.rawQuery("SELECT COUNT(*) FROM catalog_cat", null).use { it.moveToFirst() && it.getInt(0) > 0 }
        }
    }.getOrDefault(false)

    /** Closes the open database, puts [file] in its place and opens it again. */
    private fun swapIn(file: File) {
        synchronized(this) {
            db?.close()
            db = null
            val target = dbFile()
            target.parentFile?.mkdirs()
            for (suffix in listOf("", "-wal", "-shm", "-journal")) File(target.path + suffix).delete()
            if (!file.renameTo(target)) {
                file.copyTo(target, overwrite = true)
                file.delete()
            }
        }
        _generation.value = _generation.value + 1
    }

    private suspend fun fetchManifest(): dev.pfeed.domain.catalog.CatalogDeltaManifest = withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(CatalogUrls.MANIFEST).build()).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            json.decodeFromString(dev.pfeed.domain.catalog.CatalogDeltaManifest.serializer(), resp.body!!.string())
        }
    }

    private suspend fun fetchDelta(url: String): CatalogDelta = withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(url).build()).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            val text = GZIPInputStream(resp.body!!.byteStream()).bufferedReader().readText()
            json.decodeFromString(CatalogDelta.serializer(), text)
        }
    }

    /**
     * The result of the first load of a feed the catalog builder couldn't check (a source GitHub's
     * servers can't reach): one that showed posts is marked checked; one the site answered with
     * nothing at all is taken out of this phone's catalog. Errors (a site resting, no connection)
     * decide nothing.
     */
    suspend fun checkedOnPhone(id: String, works: Boolean) = withContext(Dispatchers.IO) {
        runCatching {
            val database = synchronized(this@CatalogRepository) { db ?: open().also { db = it } }
            val sql = database.openHelper.writableDatabase
            if (works) {
                sql.execSQL("UPDATE catalog_feed SET verified = 1, checked = ? WHERE id = ? AND verified = 0", arrayOf(System.currentTimeMillis() / 1000, id))
                return@runCatching
            }
            sql.beginTransaction()
            try {
                // Its category rows first (catalog_cat points at the row), then the row itself.
                sql.query("SELECT rowid FROM catalog_feed WHERE id = ? AND verified = 0", arrayOf(id)).use { c ->
                    if (c.moveToFirst()) {
                        val rowid = c.getLong(0)
                        sql.execSQL("DELETE FROM catalog_cat WHERE feed = ?", arrayOf(rowid))
                        sql.execSQL("DELETE FROM catalog_feed WHERE rowid = ?", arrayOf(rowid))
                    }
                }
                sql.setTransactionSuccessful()
            } finally {
                sql.endTransaction()
            }
            dev.pfeed.CrashLog.note("catalog", "an unchecked feed was empty on its first load: taken out")
        }
    }

    private suspend fun applyDelta(d: CatalogDelta): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val database = synchronized(this@CatalogRepository) { db ?: open().also { db = it } }
            val sql = database.openHelper.writableDatabase
            val codes = HashMap<String, Long>()
            sql.query("SELECT id, rowid FROM catalog_category").use { c -> while (c.moveToNext()) codes[c.getString(0)] = c.getLong(1) }
            val parentOf = dev.pfeed.domain.catalog.Taxonomy.all.associate { it.id to it.parent }
            fun codesOf(categories: List<String>) = (categories + categories.mapNotNull { parentOf[it] }).toSet().mapNotNull { codes[it] }
            sql.beginTransaction()
            try {
                val removeCat = sql.compileStatement("DELETE FROM catalog_cat WHERE cat = ? AND score = ? AND feed = ?")
                val addCat = sql.compileStatement("INSERT OR IGNORE INTO catalog_cat (cat, score, feed) VALUES (?, ?, ?)")
                // A feed's current category rows, from its row as it stands (before the change).
                fun dropCats(id: String) {
                    sql.query("SELECT rowid, categories, score FROM catalog_feed WHERE id = ?", arrayOf(id)).use { c ->
                        if (!c.moveToFirst()) return
                        val rowid = c.getLong(0); val score = c.getDouble(2)
                        for (code in codesOf(c.getString(1).split(',').filter { it.isNotEmpty() })) {
                            removeCat.bindLong(1, code); removeCat.bindDouble(2, score); removeCat.bindLong(3, rowid)
                            removeCat.executeUpdateDelete(); removeCat.clearBindings()
                        }
                    }
                }
                for (id in d.removes) {
                    dropCats(id)
                    sql.execSQL("DELETE FROM catalog_feed WHERE id = ?", arrayOf(id))
                }
                // Update in place (keeping the row's rowid), or insert: no UPSERT syntax before Android 11.
                val update = sql.compileStatement(
                    """UPDATE catalog_feed SET source = ?, host = ?, entry = ?, name = ?, kind = ?, categories = ?, items = ?, site_count = ?,
                      newest = ?, checked = ?, ok_streak = ?, score = ?, thumb = ?, verified = ? WHERE id = ?""",
                )
                val insert = sql.compileStatement(
                    """INSERT INTO catalog_feed (source, host, entry, name, kind, categories, items, site_count, newest, checked, ok_streak, score, thumb, verified, id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                )
                fun bind(st: androidx.sqlite.db.SupportSQLiteStatement, e: CatalogFeedEntity) {
                    st.bindString(1, e.source); st.bindString(2, e.host); st.bindString(3, e.entry); st.bindString(4, e.name)
                    st.bindString(5, e.kind); st.bindString(6, e.categories); st.bindLong(7, e.items.toLong()); st.bindLong(8, e.siteCount.toLong())
                    st.bindLong(9, e.newest); st.bindLong(10, e.checked); st.bindLong(11, e.okStreak.toLong()); st.bindDouble(12, e.score)
                    if (e.thumb != null) st.bindString(13, e.thumb) else st.bindNull(13)
                    st.bindLong(14, if (e.verified) 1 else 0); st.bindString(15, e.id)
                }
                for (f in d.upserts) {
                    dropCats(f.id)
                    val e = CatalogFeedEntity.of(f)
                    bind(update, e)
                    val changed = update.executeUpdateDelete(); update.clearBindings()
                    if (changed == 0) { bind(insert, e); insert.executeInsert(); insert.clearBindings() }
                    val rowid = sql.query("SELECT rowid FROM catalog_feed WHERE id = ?", arrayOf(f.id)).use { c -> if (c.moveToFirst()) c.getLong(0) else -1L }
                    if (rowid < 0) continue
                    for (code in codesOf(f.categories)) {
                        addCat.bindLong(1, code); addCat.bindDouble(2, f.score); addCat.bindLong(3, rowid)
                        addCat.executeInsert(); addCat.clearBindings()
                    }
                }
                sql.execSQL("INSERT OR REPLACE INTO catalog_meta (k, v) VALUES ('version', ?)", arrayOf(d.toVersion.toString()))
                sql.setTransactionSuccessful()
            } finally {
                sql.endTransaction()
            }
            _generation.value = _generation.value + 1
            dev.pfeed.CrashLog.note("catalog", "updated: ${d.upserts.size} new or changed, ${d.removes.size} gone")
            true
        }.getOrElse {
            dev.pfeed.CrashLog.note("catalog", "update failed: ${it.message ?: it.javaClass.simpleName}")
            false
        }
    }

    // ── follow / mute / hide ──

    /** Your choice for a feed (or a source, with [FeedPref.sourceTarget]), or null. */
    suspend fun pref(target: String): FeedPref? = withContext(Dispatchers.IO) {
        kv.get(PREF_PREFIX + target)?.value?.toIntOrNull()?.let(FeedPref::of)
    }

    /** Sets (or with null clears) your choice for a feed or a whole source. */
    suspend fun setPref(target: String, pref: FeedPref?) = withContext(Dispatchers.IO) {
        val key = PREF_PREFIX + target
        if (pref == null) {
            kv.delete(key)
            runCatching { dao().clearPref(target) }
        } else {
            val now = System.currentTimeMillis()
            kv.upsert(KvEntity(key, pref.code.toString(), now))
            runCatching { dao().setPref(FeedPrefEntity(target, pref.code, now)) }
        }
        _generation.value = _generation.value + 1
    }

    /** Copies your choices into the catalog database (after a swap, it starts with none). */
    private suspend fun mirrorPrefs() {
        val dao = dao()
        for (key in kv.keysWithPrefix(PREF_PREFIX)) {
            val row = kv.get(key) ?: continue
            val code = row.value.toIntOrNull() ?: continue
            dao.setPref(FeedPrefEntity(key.removePrefix(PREF_PREFIX), code, row.updatedAt))
        }
    }

    companion object {
        const val DB_NAME = "catalog.db"
        private const val OPEN_REFRESH_GAP_MS = 5 * 60_000L
        private const val PREF_PREFIX = "feedpref:"
    }
}
