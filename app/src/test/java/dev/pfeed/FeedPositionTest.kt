package dev.pfeed

import dev.pfeed.data.repo.FeedPosition
import dev.pfeed.domain.model.FeedMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FeedPositionTest {
    private fun post(i: Int, source: String = "tube") = item("p$i", source = source)

    @Test fun keepsAFewBehindAndARunAhead() {
        val list = (0 until 100).map { post(it) }
        val w = FeedPosition.window(FeedMode.FOR_YOU, list, 50, now = 1)!!
        assertEquals(FeedPosition.BEHIND + 1 + FeedPosition.AHEAD, w.items.size)
        assertEquals("p50", w.items[w.index].id)
    }

    @Test fun skipsLinksThatExpireAndKeepsTheRightIndex() {
        val list = listOf(post(0, "redgifs"), post(1), post(2, "redgifs"), post(3))
        val w = FeedPosition.window(FeedMode.FOR_YOU, list, 3, now = 1)!!
        assertEquals(listOf("p1", "p3"), w.items.map { it.id })
        assertEquals(1, w.index)
    }

    @Test fun nothingKeptWhenTheCurrentPostCantBe() {
        assertNull(FeedPosition.window(FeedMode.FOR_YOU, listOf(post(0, "redgifs")), 0, now = 1))
    }
}
