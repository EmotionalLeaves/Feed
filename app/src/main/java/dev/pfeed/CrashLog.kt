package dev.pfeed

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * The app's own problem log, because there's no logcat on the phone it runs on.
 *
 * Keeps the last crash (stack trace, app and Android versions, device) and a rolling log of
 * non-fatal problems: a source that wouldn't load, a video that wouldn't play, an update that failed.
 * Entries name sites and kinds of post, never titles, people or what was on screen. Everything stays
 * in the app's private storage until you copy or share it from Settings → Help → Diagnostics.
 */
object CrashLog {
    private const val MAX_LINES = 300
    private const val DIR = "diagnostics"

    @Volatile private var appContext: Context? = null
    private val lines = ArrayDeque<String>()
    private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "diagnostics").apply { isDaemon = true } }
    private val stamp = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

    private fun dir(context: Context) = File(context.filesDir, DIR).apply { mkdirs() }
    private fun crashFile(context: Context) = File(dir(context), "last_crash.txt")
    private fun logFile(context: Context) = File(dir(context), "log.txt")
    private fun pendingFile(context: Context) = File(dir(context), "crash_pending")

    fun install(context: Context) {
        val app = context.applicationContext
        appContext = app
        // Older versions kept the crash at the top of filesDir: carry it over once.
        runCatching {
            val legacy = File(app.filesDir, "last_crash.txt")
            if (legacy.exists()) { legacy.copyTo(crashFile(app), overwrite = true); legacy.delete() }
        }
        writer.execute {
            runCatching {
                val saved = logFile(app).takeIf { it.exists() }?.readLines().orEmpty().takeLast(MAX_LINES)
                synchronized(lines) { saved.asReversed().forEach { lines.addFirst(it) }; trim() }
            }
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching {
                crashFile(app).writeText(header() + "Thread: ${thread.name}\nAt: ${stamp.format(Date())}\n\n" + e.stackTraceToString().take(20_000))
                pendingFile(app).writeText("1")
                val line = "${stamp.format(Date())} crash ${e.javaClass.simpleName}: ${e.message?.take(160)}"
                synchronized(lines) { lines.addLast(line); trim() }
                logFile(app).writeText(synchronized(lines) { lines.joinToString("\n") })
            }
            previous?.uncaughtException(thread, e)
        }
    }

    /**
     * A non-fatal problem worth seeing later. [area] is a short word ("source", "play", "update");
     * [message] must not contain titles, names or anything about what was being viewed.
     */
    fun note(area: String, message: String) {
        val line = "${stamp.format(Date())} $area ${scrub(message).take(240)}"
        synchronized(lines) {
            // The same problem over and over says nothing new: count it instead of repeating it.
            val last = lines.lastOrNull()
            if (last != null && last.substringAfter(' ').substringAfter(' ').substringBefore(" ×") == line.substringAfter(' ').substringAfter(' ')) {
                val n = last.substringAfterLast(" ×", "1").toIntOrNull() ?: 1
                lines.removeLast()
                lines.addLast(line + " ×${n + 1}")
            } else {
                lines.addLast(line)
            }
            trim()
        }
        val app = appContext ?: return
        writer.execute { runCatching { logFile(app).writeText(synchronized(lines) { lines.joinToString("\n") }) } }
    }

    private val URL = Regex("""https?://([^/\s?#]+)\S*""")

    /** Links become just their site: a path can spell out what was being watched. */
    internal fun scrub(message: String): String = message.replace('\n', ' ').replace(URL) { it.groupValues[1] }

    private fun trim() { while (lines.size > MAX_LINES) lines.removeFirst() }

    private fun header(): String =
        "Feed ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) on Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), " +
            "${Build.MANUFACTURER} ${Build.MODEL}, ${Build.SUPPORTED_ABIS.firstOrNull().orEmpty()}\n"

    /** The last crash's report, if one is kept. */
    fun read(context: Context): String? = crashFile(context).takeIf { it.exists() }?.readText()

    fun recent(): List<String> = synchronized(lines) { lines.toList() }

    /** Everything worth pasting into a bug report: device, last crash, recent problems (newest last). */
    fun report(context: Context): String = buildString {
        append(header())
        val rt = Runtime.getRuntime()
        append("Memory: ${(rt.totalMemory() - rt.freeMemory()) / 1_048_576} of ${rt.maxMemory() / 1_048_576} MB in use\n\n")
        val crash = read(context)
        if (crash != null) append("── Last crash ──\n").append(crash.trim()).append("\n\n")
        val recent = recent()
        append("── Recent problems (${recent.size}) ──\n")
        if (recent.isEmpty()) append("None.\n") else recent.forEach { append(it).append('\n') }
    }

    /** True once after a crash: the next launch may offer the report. */
    fun takeCrashOffer(context: Context): Boolean {
        val f = pendingFile(context)
        if (!f.exists()) return false
        f.delete()
        return read(context) != null
    }

    fun clear(context: Context) {
        crashFile(context).delete()
        pendingFile(context).delete()
        synchronized(lines) { lines.clear() }
        writer.execute { runCatching { logFile(context).delete() } }
    }
}
