package dev.pfeed.domain.filter

import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardRulesTest {
    private fun item(title: String?, vararg tags: String) = MediaItem(
        id = "1", sourceId = "test", type = MediaType.IMAGE, title = title, creator = null, tags = tags.toList(),
        durationSec = null, thumbnailUrl = null, pageUrl = "https://example.com/1", publishedAt = null,
    )

    @Test fun blocksAssaultHiddenCameraAndBestialityTags() {
        listOf("rape", "Non-Consensual", "hidden_camera", "spycam", "upskirt", "voyeur", "bestiality", "zoophilia", "feral", "drugged", "gang_rape_scene")
            .forEach { assertFalse(it, HardRules.allowsTag(it)) }
        assertFalse(HardRules.allows(item(null, "blonde", "hidden camera")))
    }

    @Test fun blocksTitlesWithBlockedWordsOrPhrases() {
        assertFalse(HardRules.allowsTitle("Caught on hidden cam in the shower"))
        assertFalse(HardRules.allowsTitle("Upskirt compilation"))
        assertFalse(HardRules.allowsTitle("She was passed out"))
    }

    @Test fun blockedQueriesAndFeedNames() {
        listOf("rape", "hidden cam", "spy camera", "zoo", "voyeur videos", "teen loli", "16yo", "sleeping")
            .forEach { assertFalse(it, HardRules.allowsText(it)) }
    }

    @Test fun ordinaryContentPasses() {
        listOf("blonde", "grape", "drapes", "cosplay", "therapist", "milf", "lesbian", "anthro")
            .forEach { assertTrue(it, HardRules.allowsTag(it)) }
        assertTrue(HardRules.allowsText("big ass latina"))
        assertTrue(HardRules.allowsTitle("Therapist roleplay with a happy ending"))
        assertTrue(HardRules.allows(item("Hot shower solo", "solo", "shower")))
    }
}
