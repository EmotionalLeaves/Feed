package dev.pfeed.catalog

import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NameMatchTest {
    private fun item(title: String, tags: List<String> = emptyList(), creator: String? = null) =
        MediaItem(id = title, sourceId = "tube", type = MediaType.VIDEO, title = title, creator = creator, tags = tags,
            durationSec = null, thumbnailUrl = null, pageUrl = "https://x/$title", publishedAt = null)

    @Test fun resultsAboutTheNameCount() {
        val items = List(4) { item("Anna Bell Peaks scene $it") } + List(6) { item("Other $it") } + item("x", tags = listOf("anna-bell-peaks"))
        assertTrue(NameMatch.about("Anna Bell Peaks", items))
    }

    @Test fun popularFallbackDoesNotCount() {
        assertFalse(NameMatch.about("Some Name", List(12) { item("Hot video $it") }))
    }

    @Test fun twoMentionsAreNotEnough() {
        assertFalse(NameMatch.about("Jane Roe", listOf(item("Jane Roe 1"), item("JaneRoe 2"), item("a"), item("b"))))
    }

    @Test fun uploaderNameCounts() {
        assertTrue(NameMatch.about("Jane Roe", List(4) { item("clip $it", creator = "jane_roe") }))
    }

    @Test fun shortNamesNeedWholeWords() {
        assertFalse(NameMatch.about("Ana", List(6) { item("banana split anal $it") }))
        assertTrue(NameMatch.about("Ana", List(4) { item("Ana gets wet $it") }))
    }

    @Test fun runTogetherTagsCount() {
        assertTrue(NameMatch.about("Lena Paul", List(4) { item("clip $it", tags = listOf("lenapaul")) }))
    }
}
