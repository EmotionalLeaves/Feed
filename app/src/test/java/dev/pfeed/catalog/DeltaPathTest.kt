package dev.pfeed.catalog

import dev.pfeed.domain.catalog.CatalogDeltaManifest
import dev.pfeed.domain.catalog.CatalogDeltaManifest.Link
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeltaPathTest {
    private val m = CatalogDeltaManifest(latest = 4, links = listOf(Link(1, 2, "a", 10), Link(2, 3, "b", 20), Link(3, 4, "c", 30)), full = 50)

    @Test fun pathFromAnyVersion() {
        assertEquals(listOf("a", "b", "c"), m.path(1)!!.map { it.file })
        assertEquals(listOf("c"), m.path(3)!!.map { it.file })
        assertEquals(emptyList<Link>(), m.path(4))
    }

    @Test fun brokenChainHasNoPath() = assertNull(m.path(0))

    @Test fun longChainsOutweighTheFullDownload() {
        assertEquals(60L, m.path(1)!!.sumOf { it.bytes })
        assert(m.path(1)!!.sumOf { it.bytes } > m.full)
        assert(m.path(3)!!.sumOf { it.bytes } < m.full)
    }

    @Test fun oldManifestsStillRead() {
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        val old = json.decodeFromString(CatalogDeltaManifest.serializer(), """{"latest":2,"links":[{"from":1,"to":2,"file":"x"}]}""")
        assertEquals(0L, old.full)
        assertEquals(0L, old.links[0].bytes)
    }
}
