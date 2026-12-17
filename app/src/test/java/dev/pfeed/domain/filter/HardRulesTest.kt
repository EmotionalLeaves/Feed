package dev.pfeed.domain.filter

import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardRulesTest {
    private fun item(sourceId: String, title: String?, vararg tags: String, url: String = "https://example.com/1") = MediaItem(
        id = "1", sourceId = sourceId, type = MediaType.IMAGE, title = title, creator = null, tags = tags.toList(),
        durationSec = null, thumbnailUrl = null, pageUrl = url, publishedAt = null,
    )

    @Test fun realContentDropsHiddenCameraLeaksRealAssaultAndBestiality() {
        listOf("hidden_camera", "Hidden Cam", "spycam", "upskirt", "revenge porn", "leaked_sex_tape", "real_rape", "bestiality", "zoo")
            .forEach { assertFalse(it, HardRules.allowsTag(it, realPeople = true)) }
        assertFalse(HardRules.allows(item("tube", "Caught on hidden cam in the shower")))
        assertFalse(HardRules.allows(item("tube", "My ex's leaked sex tape")))
        assertFalse(HardRules.allows(item("booru", null, "upskirt", url = "https://realbooru.com/index.php?id=1")))
        assertFalse(HardRules.allows(item("booru", null, "hidden_camera", "photo_(medium)", url = "https://danbooru.donmai.us/1")))
    }

    @Test fun kinkFantasyAndRolePlayStay() {
        // Consensual categories with strong-sounding names are never filtered, real or drawn.
        listOf("forced", "rough", "rough_sex", "spy", "voyeur", "voyeurism", "sleeping", "passed_out", "drugged",
            "noncon", "rape_fantasy", "cnc", "hypnosis", "bondage", "public", "exhibitionism", "fake_taxi", "caught",
            "struggle", "snuff", "leaked", "onlyfans_leak")
            .forEach { assertTrue(it, HardRules.allowsTag(it, realPeople = true)) }
        assertTrue(HardRules.allows(item("tube", "Rough forced orgasm role play", "rough", "forced")))
        assertTrue(HardRules.allows(item("tube", "Public sex at the zoo")))
        assertTrue(HardRules.allows(item("redgifs", "Sleeping beauty cosplay")))
    }

    @Test fun drawnContentKeepsEverythingButMinorsAndRealPersonFakes() {
        listOf("hidden_camera", "upskirt", "bestiality", "feral", "zoophilia", "rape", "snuff")
            .forEach { assertTrue(it, HardRules.allowsTag(it, realPeople = false)) }
        assertTrue(HardRules.allows(item("booru", null, "feral", "upskirt", url = "https://e621.net/posts/1")))
        assertFalse(HardRules.allows(item("booru", null, "deepfake", url = "https://rule34.xxx/1")))
        assertFalse(HardRules.allowsText("loli", realPeople = false))
    }

    @Test fun coomerAndKemonoAreOrdinarySources() {
        assertTrue(HardRules.allows(item("kemono", "New set", "lingerie", url = "https://coomer.st/onlyfans/user/x/post/1")))
    }

    @Test fun searchScope() {
        assertEquals(HardRules.Scope.NONE, HardRules.queryScope("teen loli"))
        assertEquals(HardRules.Scope.NONE, HardRules.queryScope("16yo"))
        assertEquals(HardRules.Scope.NONE, HardRules.queryScope("celebrity deepfake"))
        assertEquals(HardRules.Scope.DRAWN_ONLY, HardRules.queryScope("hidden cam"))
        assertEquals(HardRules.Scope.DRAWN_ONLY, HardRules.queryScope("bestiality"))
        listOf("rough", "forced", "spy", "voyeur", "big ass latina", "rape fantasy", "sleeping", "public")
            .forEach { assertEquals(it, HardRules.Scope.ALL, HardRules.queryScope(it)) }
    }

    @Test fun catalogFeedsAreJudgedByTheirOwnName() {
        assertFalse(HardRules.allowsFeed("tube", "example.com", "Hidden Cam"))
        assertTrue(HardRules.allowsFeed("booru", "rule34.xxx", "hidden_camera"))
        assertTrue(HardRules.allowsFeed("tube", "example.com", "Rough Sex"))
    }

    /**
     * The blocklist only grows (in specificity). Every term here must stay blocked; adding terms is
     * fine, removing one from HardRules makes this fail.
     */
    @Test fun blocklistNeverShrinks() {
        val everywhere = listOf("deepfake", "deepfakes", "deep_fake", "celebrity_fake", "celebrity_fakes", "celeb_fake", "celeb_fakes")
        val onReal = listOf(
            "hidden_camera", "hidden_cam", "hiddencam", "spycam", "spy_cam", "upskirt", "downblouse", "creepshot",
            "creepshots", "secretly_filmed", "toilet_cam", "locker_room_cam", "changing_room_cam", "revenge_porn",
            "leaked_nudes", "leaked_sex_tape", "stolen_nudes", "fappening", "the_fappening", "icloud_leak",
            "real_rape", "actual_rape", "true_rape", "rape_footage", "real_assault", "assault_footage",
            "real_sexual_assault", "bestiality", "zoophilia", "zoophile", "zoo", "zoosadism", "animal_sex",
            "dog_sex", "horse_sex",
        )
        val minors = listOf("loli", "lolicon", "shota", "shotacon", "toddlercon", "jailbait", "child", "preteen", "underage", "16yo")
        everywhere.forEach {
            assertFalse("$it must stay blocked everywhere", HardRules.allowsText(it, realPeople = false))
            assertFalse("$it must stay blocked as a tag", HardRules.allowsTag(it, realPeople = false))
        }
        onReal.forEach {
            assertFalse("$it must stay blocked on real content", HardRules.allowsText(it, realPeople = true))
            assertFalse("$it must stay blocked as a real tag", HardRules.allowsTag(it, realPeople = true))
        }
        minors.forEach { assertFalse("$it must stay blocked", HardRules.allowsText(it, realPeople = false)) }
    }
}
