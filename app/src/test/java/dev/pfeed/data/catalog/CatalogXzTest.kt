package dev.pfeed.data.catalog

import org.junit.Assert.assertEquals
import org.junit.Test
import java.security.MessageDigest

/** The catalog workflow packs with xz -9e and a 16 MB dictionary; the app's reader must unpack exactly that. */
class CatalogXzTest {
    @Test fun readsTheWorkflowsXzSettings() {
        val packed = javaClass.classLoader!!.getResourceAsStream("catalog_sample.db.xz")!!
        val bytes = org.tukaani.xz.XZInputStream(packed.buffered()).use { it.readBytes() }
        assertEquals(364544, bytes.size)
        assertEquals("SQLite format 3", String(bytes, 0, 15))
        val sha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        assertEquals("aa53a43b9a4a16503a807f9b0229010224e8722f2473d2fd0ce949ac10464ef8", sha)
    }
}
