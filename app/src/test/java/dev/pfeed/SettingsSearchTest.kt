package dev.pfeed

import dev.pfeed.ui.settings.rankSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSearchTest {
    private val rows = listOf(
        "Start muted" to "Sound off until you turn it on",
        "Picture-in-picture" to "Keep a video playing in a small window",
        "Smart volume" to "Evens out loud and quiet videos",
        "Volume keys" to "Use them to skip posts",
        "Data saver on mobile data" to null,
        "App lock" to "PIN or fingerprint",
    )
    private fun find(q: String) = rankSettings(rows, q, { it.first }, { it.second }).map { it.first }

    @Test fun `titles starting with the word come first, then titles, then descriptions`() {
        assertEquals(listOf("Volume keys", "Smart volume"), find("volume"))
        assertEquals(listOf("Picture-in-picture"), find("window"))
    }

    @Test fun `every word must match, in any order, any case`() {
        assertEquals(listOf("Data saver on mobile data"), find("MOBILE saver"))
        assertEquals(emptyList<String>(), find("mobile lock"))
        assertEquals(emptyList<String>(), find("   "))
    }
}
