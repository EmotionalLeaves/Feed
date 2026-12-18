package dev.pfeed.domain.search

import java.io.File

/**
 * Searches that found little, kept only on this phone (a small file in the app's private storage,
 * never sent anywhere): each one is a missing line in [SearchDictionary]. Settings lists them, with
 * a button to clear them.
 */
object SearchGaps {
    data class Gap(val query: String, val results: Int, val times: Int, val lastAt: Long)

    private const val MAX = 100
    @Volatile private var file: File? = null
    private val gaps = LinkedHashMap<String, Gap>()
    private var loaded = false

    /** Called once at app start with the app's private files folder. */
    fun init(dir: File) {
        file = File(dir, "search_gaps.tsv")
    }

    /** A search that came back thin: [results] is how many it found (0 when nothing matched). */
    fun note(query: String, results: Int, catalog: Boolean = false) {
        val q = QueryPlan.clean(query).take(80)
        if (q.length < 2) return
        synchronized(this) {
            load()
            val old = gaps.remove(q)
            gaps[q] = Gap(q, if (catalog && old != null) minOf(old.results, results) else results, (old?.times ?: 0) + 1, System.currentTimeMillis())
            while (gaps.size > MAX) gaps.remove(gaps.keys.first())
            save()
        }
    }

    /** Newest first. */
    fun list(): List<Gap> = synchronized(this) { load(); gaps.values.reversed() }

    fun clear() = synchronized(this) {
        gaps.clear()
        loaded = true
        runCatching { file?.delete() }
    }

    private fun load() {
        if (loaded) return
        loaded = true
        val f = file ?: return
        runCatching {
            if (!f.exists()) return
            f.readLines().forEach { line ->
                val p = line.split('\t')
                if (p.size >= 4) gaps[p[0]] = Gap(p[0], p[1].toIntOrNull() ?: 0, p[2].toIntOrNull() ?: 1, p[3].toLongOrNull() ?: 0)
            }
        }
    }

    private fun save() {
        val f = file ?: return
        runCatching { f.writeText(gaps.values.joinToString("\n") { "${it.query}\t${it.results}\t${it.times}\t${it.lastAt}" }) }
    }
}
