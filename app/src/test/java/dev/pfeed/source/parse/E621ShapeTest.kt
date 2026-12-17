package dev.pfeed.source.parse

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** e621 changed its API in late 2026 (a bare array, "files" groups, flat tags); a real answer, trimmed to two posts. */
class E621ShapeTest {
    @Test fun parsesTheNewShape() {
        val text = javaClass.classLoader!!.getResource("e621_posts_2026.json")!!.readText()
        val items = BooruParser.parse(Json.parseToJsonElement(text), "e621.net")
        assertEquals(2, items.size)
        val first = items.first()
        assertTrue(first.id.startsWith("e621.net/"))
        assertTrue(first.extras["media"]!!.startsWith("https://static1.e621.net/"))
        assertTrue(first.thumbnailUrl!!.contains("/preview/"))
        assertTrue(first.tags.size > 5)
        assertTrue(first.publishedAt != null)
        assertEquals("e", first.extras["rating"])
    }
}
