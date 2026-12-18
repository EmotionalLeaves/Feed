package dev.pfeed

import dev.pfeed.data.repo.SearchRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchMixTest {
    @Test
    fun `best first, never more than two in a row from one source while others remain`() {
        val sorted = (1..6).map { item("a$it", source = "redgifs") } + (1..3).map { item("b$it", source = "tube") }
        val out = SearchRepository.mixForTest(sorted)
        assertEquals(sorted.size, out.size)
        assertEquals("a1", out[0].id) // the best stays first
        for (i in 0 until out.size - 2) {
            val run = out.subList(i, i + 3).map { it.sourceId }.distinct().size == 1
            // A run of three is only allowed once no other source is left to break it up.
            if (run) assertTrue("run of three at $i: ${out.map { it.id }}", out.drop(i + 3).all { it.sourceId == out[i].sourceId })
        }
        // Within a source the order is kept.
        assertEquals(listOf("a1", "a2", "a3", "a4", "a5", "a6"), out.filter { it.sourceId == "redgifs" }.map { it.id })
    }
}

class SearchMatchTest {
    private fun q(query: String) = Triple(
        query.lowercase(),
        dev.pfeed.domain.reco.Features.normalizeTag(query.lowercase()),
        query.lowercase().split(Regex("\\s+")).filter { it.length >= 2 },
    )

    private fun score(item: dev.pfeed.domain.model.MediaItem, query: String): Double {
        val (ql, qt, w) = q(query)
        return SearchRepository.queryMatchScore(item, ql, qt, w)
    }

    @Test
    fun `an item unrelated to the query scores zero`() {
        // On-taste, high quality, but the word appears nowhere in it.
        val unrelated = item("x", source = "tube", title = "Hot afternoon by the pool", tags = listOf("blonde", "outdoor"))
        assertEquals(0.0, score(unrelated, "redhead"), 0.0001)
        // Whereas a real match scores above zero.
        assertTrue(score(item("y", title = "Cute redhead next door"), "redhead") > 0)
        assertTrue(score(item("z", tags = listOf("redhead", "milf")), "redhead") > 0)
    }

    @Test
    fun `a credited performer counts as a match even when the title doesn't name her`() {
        val m = item("p", source = "tube", title = "Breakthrough session").let {
            it.copy(extras = mapOf(dev.pfeed.domain.reco.Mentions.PERFORMERS to "Lena Paul,Someone Else"))
        }
        assertTrue(score(m, "lena paul") > 0)
        assertEquals(0.0, score(m, "riley reid"), 0.0001)
    }

    @Test
    fun `one-word queries get credit too, not only multi-word ones`() {
        // The old scorer gave single words no partial credit; a bare tag match must still count.
        assertTrue(score(item("a", tags = listOf("cosplay")), "cosplay") > 0)
    }

    @Test
    fun `the same scene from two sites shows once`() {
        val a = item("s1/1", source = "tube", title = "Stepsister helps in the laundry room", duration = 600)
        val b = item("s2/2", source = "tube", title = "Stepsister helps in the laundry room HD", duration = 603)
        val diff = item("s3/3", source = "tube", title = "Completely different gym workout scene", duration = 600)
        val out = SearchRepository.collapseScenes(listOf(a, b, diff))
        assertEquals(2, out.size)
        assertTrue(out.any { it.id == "s1/1" } && out.any { it.id == "s3/3" })
        // A numbered part is a different video, not a duplicate.
        val p1 = item("p/1", source = "tube", title = "Backroom casting couch episode 11", duration = 600)
        val p2 = item("p/2", source = "tube", title = "Backroom casting couch episode 12", duration = 600)
        assertEquals(2, SearchRepository.collapseScenes(listOf(p1, p2)).size)
    }
}

class QueryMatchTest {
    private val Q = dev.pfeed.domain.reco.QueryMatch
    private fun t(title: String? = null, tags: List<String> = emptyList()) = item("x", source = "tube", title = title, tags = tags)

    @Test fun `whole words only`() {
        assertEquals(0.0, Q.score(t("Classic massage in the grass"), "ass"), 0.0001)
        assertEquals(0.0, Q.score(t("Canal boat trip"), "anal"), 0.0001)
        assertTrue(Q.score(t("Big ass compilation"), "ass") >= Q.MATCH)
    }

    @Test fun `plurals and filler words`() {
        assertTrue(Q.score(t("Two blondes at the beach"), "blonde porn") >= Q.MATCH)
        assertTrue(Q.score(t(tags = listOf("big_tits", "outdoor")), "big tits videos") >= Q.MATCH)
    }

    @Test fun `a partial match is not a match`() {
        val s = Q.score(t("Latina in the kitchen"), "big tits latina")
        assertTrue(s > 0 && s < Q.MATCH)
        assertTrue(Q.score(t("Big tits latina stepmom"), "big tits latina") >= Q.MATCH)
    }

    @Test fun `the exact phrase beats words scattered`() {
        assertTrue(Q.score(t("Riley Reid solo"), "riley reid") > Q.score(t("Reid meets Riley"), "riley reid"))
    }

    @Test fun `plural forms meet their singular`() {
        assertTrue(Q.score(t("Girl with glasses"), "glass") >= Q.MATCH)
        assertTrue(Q.score(t("Sweet kisses"), "kiss") >= Q.MATCH)
        assertTrue(Q.score(t("Two pussies"), "pussy") >= Q.MATCH)
    }

    @Test fun `run-together tags count`() {
        assertTrue(Q.score(t(tags = listOf("bigtits")), "big tits") >= Q.MATCH)
    }
}

class CatalogSearchRankTest {
    private val C = dev.pfeed.domain.catalog.CatalogFeeds

    @Test fun `whole words except the one being typed`() {
        // Short words whole, longer ones (and the last) as prefixes; dictionary terms bring their meanings.
        assertEquals("zap OR zaps zorbulax*", C.ftsQuery("Zap zorbulax"))
        assertTrue(C.ftsQuery("big ass")!!.startsWith("\"big ass\" OR booty"))
    }

    @Test fun `exact names first, then starts with, contains, all words`() {
        val names = listOf("Fisting anal gaping", "Anal", "Anal creampie", "Hardcore anal", "Gaping")
        val ranked = names.sortedBy { C.nameTier(it, "anal") }
        assertEquals(listOf("Anal", "Anal creampie", "Fisting anal gaping", "Hardcore anal", "Gaping"), ranked)
    }
}
