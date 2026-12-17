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
        .build()

    /** The catalog's DAO (opening the database on first use). */
    fun dao(): CatalogDao = (db ?: synchronized(this) { db ?: open().also { db = it } }).catalogDao()

    suspend fun version(): Long = withContext(Dispatchers.IO) { runCatching { dao().meta("version")?.toLong() }.getOrNull() ?: 0L }

    suspend fun feedCount(): Int = withContext(Dispatchers.IO) { runCatching { dao().count() }.getOrDefault(0) }

    /** First launch: the whole catalog, unless one is already installed. */
    suspend fun ensureInstalled(): Boolean = if (feedCount() > 0) true else downloadFull()

    /** Background refresh: a delta when it follows on from this version, otherwise the full catalog. */
    suspend fun refresh(): Boolean = lock.withLock {
        val have = version()
        if (have == 0L) return@withLock downloadFullLocked()
        val delta = runCatching { fetchDelta() }.getOrElse { return@withLock false }
        when {
            delta.toVersion <= have -> true
            delta.fromVersion == have -> applyDelta(delta)
            else -> downloadFullLocked()
        }
    }

    suspend fun downloadFull(): Boolean = lock.withLock { downloadFullLocked() }

    private suspend fun downloadFullLocked(): Boolean = withContext(Dispatchers.IO) {
        val tmpGz = File(context.cacheDir, "catalog-download.db.gz")
        val tmpDb = File(context.cacheDir, "catalog-download.db")
        try {
            _sync.value = Sync.Downloading(0, 0)
            val req = Request.Builder().url(CatalogUrls.FULL).build()
            // A big file on a slow connection: no overall time limit, only a stall limit.
            val client = http.newBuilder().callTimeout(0, java.util.concurrent.TimeUnit.SECONDS).readTimeout(60, java.util.concurrent.TimeUnit.SECONDS).build()
            client.newCall(req).execute().use { resp ->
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
            GZIPInputStream(tmpGz.inputStream().buffered(), 1 shl 16).use { input -> tmpDb.outputStream().buffered().use { input.copyTo(it) } }
            tmpGz.delete()
            if (!looksValid(tmpDb)) throw IOException("the downloaded catalog isn't readable")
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
    private fun finishInstall() {
        val started = System.currentTimeMillis()
        val database = synchronized(this) { db ?: open().also { db = it } }
        val sql = database.openHelper.writableDatabase
        val hasCategories = sql.query("SELECT 1 FROM catalog_feed_category LIMIT 1").use { it.moveToFirst() }
        if (!hasCategories) {
            val parentOf = dev.pfeed.domain.catalog.Taxonomy.all.associate { it.id to it.parent }
            sql.beginTransaction()
            try {
                val insert = sql.compileStatement("INSERT OR IGNORE INTO catalog_feed_category (cat, id, score, newest, ok_streak) VALUES (?, ?, ?, ?, ?)")
                sql.query("SELECT id, categories, score, newest, ok_streak FROM catalog_feed").use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0)
                        val cats = c.getString(1).split(',').filter { it.isNotEmpty() }
                        for (cat in (cats + cats.mapNotNull { parentOf[it] }).toSet()) {
                            insert.bindString(1, cat); insert.bindString(2, id); insert.bindDouble(3, c.getDouble(2))
                            insert.bindLong(4, c.getLong(3)); insert.bindLong(5, c.getLong(4))
                            insert.executeInsert()
                            insert.clearBindings()
                        }
                    }
                }
                sql.setTransactionSuccessful()
            } finally {
                sql.endTransaction()
            }
        }
        val hasSearch = sql.query("SELECT 1 FROM catalog_fts LIMIT 1").use { it.moveToFirst() }
        if (!hasSearch) sql.execSQL("INSERT INTO catalog_fts(catalog_fts) VALUES('rebuild')")
        val ms = System.currentTimeMillis() - started
        dev.pfeed.CrashLog.note("catalog", "indexes built in $ms ms")
        if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog indexes built in $ms ms")
    }

    /** A real SQLite file of this layout version, with feeds in it. */
    private fun looksValid(file: File): Boolean = runCatching {
        android.database.sqlite.SQLiteDatabase.openDatabase(file.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY).use { d ->
            d.version == CatalogUrls.SCHEMA &&
                d.rawQuery("SELECT COUNT(*) FROM catalog_feed", null).use { it.moveToFirst() && it.getInt(0) > 0 }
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

    private suspend fun fetchDelta(): CatalogDelta = withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(CatalogUrls.DELTA).build()).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            val text = GZIPInputStream(resp.body!!.byteStream()).bufferedReader().readText()
            json.decodeFromString(CatalogDelta.serializer(), text)
        }
    }

    private suspend fun applyDelta(d: CatalogDelta): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dao = dao()
            val database = db ?: return@runCatching false
            database.withTransaction {
                if (d.removes.isNotEmpty()) d.removes.chunked(500).forEach { dao.deleteFeedCategories(it); dao.deleteFeeds(it) }
                d.upserts.chunked(500).forEach { chunk ->
                    dao.deleteFeedCategories(chunk.map { it.id })
                    dao.upsertFeeds(chunk.map(CatalogFeedEntity::of))
                    dao.upsertFeedCategories(chunk.flatMap { f ->
                        (f.categories + f.categories.mapNotNull { dev.pfeed.domain.catalog.Taxonomy.byId(it)?.parent }).toSet()
                            .map { FeedCategoryEntity(it, f.id, f.score, f.newest, f.okStreak) }
                    })
                }
                dao.putMeta(CatalogMetaEntity("version", d.toVersion.toString()))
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
        private const val PREF_PREFIX = "feedpref:"
    }
}
