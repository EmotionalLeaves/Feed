package dev.pfeed.catalog

import dev.pfeed.domain.catalog.FeedKind
import dev.pfeed.domain.catalog.CatalogFeed
import dev.pfeed.domain.catalog.Taxonomy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class CatalogStoreTest {
    private fun feed(id: String, name: String, score: Double = 0.5) = CatalogFeed(
        id = id, source = "booru", host = "e621.net", entry = "{\"host\":\"e621.net\",\"tags\":\"$name rating:e\"}",
        name = name, kind = "tag", categories = Taxonomy.label(name, FeedKind.TAG, drawn = true), items = 20, siteCount = 5000,
        newest = 1_700_000_000, checked = 1_700_000_000, okStreak = 1, score = score, thumb = null,
    )

    @Test fun writesReadsAndDiffs() {
        val dir = Files.createTempDirectory("cat").toFile()
        val file = File(dir, "catalog.db")
        val a = listOf(feed("a", "anal"), feed("b", "big breasts"), feed("c", "lingerie")).associateBy { it.id }
        CatalogStore.write(file, 1, a.values)
        val (version, back) = CatalogStore.read(file)
        assertEquals(1L, version)
        assertEquals(a, back)
        val b = (a - "c") + ("b" to feed("b", "big breasts", 0.9)) + ("d" to feed("d", "femdom"))
        val d = CatalogStore.delta(1, 2, a, b)
        assertEquals(setOf("b", "d"), d.upserts.map { it.id }.toSet())
        assertEquals(listOf("c"), d.removes)
        // A re-check that only moves the check time and streak isn't sent.
        val rechecked = a.mapValues { (_, f) -> f.copy(checked = f.checked + 3600, okStreak = f.okStreak + 1, items = f.items + 1) }
        assertEquals(emptyList<String>(), CatalogStore.delta(1, 2, a, rechecked).upserts.map { it.id })
        dir.deleteRecursively()
    }

    @Test fun taxonomyLabelsAcrossSites() {
        assertTrue("acts/anal" in Taxonomy.categoriesOf("anal"))
        assertTrue("bodies/ass" in Taxonomy.categoriesOf("Big Ass"))
        assertTrue("looks/latina" in Taxonomy.categoriesOf("big ass latina"))
        assertTrue("drawn/characters" in Taxonomy.label("lucy heartfilia", FeedKind.CHARACTER, drawn = true))
        assertTrue(Taxonomy.label("something", FeedKind.TAG, drawn = true).contains("drawn/hentai"))
    }

    @Test fun idsAreStable() {
        assertEquals(CatalogStore.idOf("booru", "x"), CatalogStore.idOf("booru", "x"))
        assertEquals(16, CatalogStore.idOf("booru", "x").length)
    }
}
