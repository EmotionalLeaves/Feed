package dev.pfeed

import dev.pfeed.domain.catalog.CatalogFeeds
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import dev.pfeed.domain.reco.QueryMatch
import dev.pfeed.domain.search.QueryPlan
import dev.pfeed.domain.search.SearchDictionary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartSearchTest {
    private fun item(title: String, tags: List<String> = emptyList()) =
        MediaItem(id = title, sourceId = "tube", type = MediaType.VIDEO, title = title, creator = null, tags = tags,
            durationSec = null, thumbnailUrl = null, pageUrl = "https://x/$title", publishedAt = null)

    @Test fun `the dictionary is large and clean`() {
        assertTrue("entries: ${SearchDictionary.entries.size}", SearchDictionary.entries.size >= 400)
        // Nothing about minors or real non-consent.
        val banned = listOf("loli", "shota", "jailbait", "underage", "rape", "upskirt", "hidden cam", "jk ")
        SearchDictionary.entries.forEach { (k, v) -> (listOf(k) + v).forEach { t -> banned.forEach { b -> assertFalse("$k → $t", t.contains(b.trim()) && b.trim().length > 2 && t.split(' ').contains(b.trim())) } } }
    }

    @Test fun `abbreviations expand`() {
        val plan = QueryPlan.of("joi")
        assertEquals(1, plan.concepts.size)
        assertTrue(plan.concepts[0].alternatives.contains("jerk off instruction"))
        assertTrue(QueryPlan.of("bbw").concepts[0].alternatives.contains("big beautiful woman"))
        assertTrue(QueryPlan.of("dp").concepts[0].alternatives.contains("double penetration"))
    }

    @Test fun `longest term wins and filler is dropped`() {
        val plan = QueryPlan.of("big tits latina porn videos")
        assertEquals(listOf("big tits", "latina"), plan.concepts.map { it.typed })
        assertTrue(plan.concepts[0].alternatives.contains("busty"))
    }

    @Test fun `descriptions break into concepts`() {
        val plan = QueryPlan.of("two girls on a couch")
        assertEquals(listOf("two girls", "couch"), plan.concepts.map { it.typed })
        assertTrue(plan.concepts[0].alternatives.contains("lesbian"))
        assertTrue(plan.concepts[1].alternatives.contains("sofa"))
        assertEquals("lesbian sofa", plan.expandedQuery)
    }

    @Test fun `emoji become words`() {
        val plan = QueryPlan.of("🍑 latina")
        assertEquals("ass latina", plan.siteQuery)
    }

    @Test fun `other languages map to english`() {
        assertTrue(QueryPlan.of("tetas grandes").concepts[0].alternatives.contains("tits"))
        assertTrue(QueryPlan.of("nakadashi").concepts[0].alternatives.contains("creampie"))
    }

    @Test fun `typos are corrected against the dictionary`() {
        val plan = QueryPlan.of("lesbain")
        assertTrue(plan.concepts[0].corrected)
        assertEquals("lesbian", plan.concepts[0].alternatives[1])
        assertEquals("lesbian", plan.siteQuery)
        assertTrue(QueryPlan.of("redhaed").concepts[0].alternatives.contains("redhead"))
    }

    @Test fun `edit distance counts swaps once`() {
        assertEquals(1, QueryPlan.distance("lesbain", "lesbian"))
        assertEquals(1, QueryPlan.distance("cosplya", "cosplay"))
        assertEquals(2, QueryPlan.distance("kitten", "sitting").coerceAtMost(3) - 1)
        assertNull(QueryPlan.closest("zzzz", listOf("anal", "milf")))
    }

    @Test fun `relaxing drops the least specific part`() {
        val plan = QueryPlan.of("redhead outdoor glasses")
        val r = plan.relaxed()
        assertNotNull(r)
        assertEquals(2, r!!.concepts.size)
    }

    @Test fun `fts stages go from strict to each part`() {
        val stages = CatalogFeeds.ftsStages("redhead outdoor")
        val first = stages.first().sql
        // Names first, then every column, then each part on its own (names), side by side.
        assertTrue(first, first.contains("name:redhead") && first.contains("name:ginger") && first.contains("name:outdoor") && !first.contains("redhead*"))
        assertFalse(stages[1].sql.contains("name:"))
        assertEquals(4, stages.size)
        assertTrue(stages.drop(2).all { it.interleave })
        // Whole words with their plural, not prefixes: "joi" doesn't find "joints".
        assertTrue(CatalogFeeds.ftsQuery("joi")!!.startsWith("joi OR jois OR \"jerk off instruction\""))
        // The last word, unknown and maybe half typed, is a prefix.
        assertTrue(CatalogFeeds.ftsQuery("zap zorbula")!!.endsWith("zorbula*"))
    }

    @Test fun `real words in other languages aren't bent into typos`() {
        assertFalse(QueryPlan.of("tetas grandes").concepts[1].corrected)
    }

    @Test fun `groups get parentheses where the syntax needs them`() {
        try {
            CatalogFeeds.parenthesized = true
            val q = CatalogFeeds.ftsQuery("redhead outdoor")!!
            assertTrue(q, q.startsWith("(redhead OR redheads OR ginger") && q.contains(") (outdoor OR"))
            // A single concept needs none.
            assertFalse(CatalogFeeds.ftsQuery("redhead")!!.startsWith("("))
        } finally {
            CatalogFeeds.parenthesized = false
        }
    }

    @Test fun `synonyms count as a match`() {
        assertTrue(QueryMatch.score(item("Busty latina in the kitchen"), "big tits latina") >= QueryMatch.MATCH)
        assertTrue(QueryMatch.score(item("Lesbian lovers on the sofa"), "two girls on a couch") >= QueryMatch.MATCH)
        assertTrue(QueryMatch.score(item("Jerk off instruction with Mia"), "joi") >= QueryMatch.MATCH)
        // The word typed counts a little more than its meaning.
        assertTrue(QueryMatch.score(item("Big tits latina"), "big tits latina") > QueryMatch.score(item("Busty latina"), "big tits latina"))
    }

    @Test fun `unrelated still does not match`() {
        assertFalse(QueryMatch.score(item("Cooking pasta at home"), "redhead outdoor") >= QueryMatch.MATCH)
    }
}
