package dev.pfeed.catalog

import dev.pfeed.domain.catalog.FeedKind
import org.junit.Assert.assertEquals
import org.junit.Test

class IndexWindowTest {
    private val build = 45L * 60_000

    @Test fun windowsCoverTheWholeIndexInTurn() {
        val ix = TubeIndexDiscovery.Index("u{page}", Regex("x"), FeedKind.PERFORMER, maxPages = 250, window = 100)
        assertEquals(1..100, ix.pages(0))
        assertEquals(101..200, ix.pages(build))
        assertEquals(201..250, ix.pages(2 * build))
        assertEquals(1..100, ix.pages(3 * build))
    }

    @Test fun noWindowReadsEverything() {
        assertEquals(1..80, TubeIndexDiscovery.Index("u", Regex("x"), FeedKind.TAG, maxPages = 80).pages(5 * build))
    }
}
