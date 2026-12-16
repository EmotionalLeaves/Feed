package dev.pfeed

import org.junit.Assert.assertEquals
import org.junit.Test

class DiagnosticsTest {
    @Test fun linksKeepOnlyTheirSite() {
        val s = CrashLog.scrub("HTTP 404 https://www.example.com/video/some-title-here?x=1 then http://cdn.test/a.mp4")
        assertEquals("HTTP 404 www.example.com then cdn.test", s)
    }

    @Test fun repeatedProblemsAreCounted() {
        CrashLog.note("play", "site.test VIDEO: stalled")
        CrashLog.note("play", "site.test VIDEO: stalled")
        CrashLog.note("play", "site.test VIDEO: stalled")
        val last = CrashLog.recent().last()
        assert(last.endsWith("play site.test VIDEO: stalled ×3")) { last }
        assertEquals(1, CrashLog.recent().count { "site.test VIDEO: stalled" in it })
    }
}
