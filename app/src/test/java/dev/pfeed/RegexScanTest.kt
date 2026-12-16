package dev.pfeed

import dev.pfeed.source.parse.scan
import org.junit.Assert.assertEquals
import org.junit.Test

class RegexScanTest {
    @Test fun `same matches, groups and ranges as findAll`() {
        val re = Regex("""href="(/v/(\d+))"(?: title="([^"]*)")?""")
        val page = """<a href="/v/1" title="One"> <a href="/v/22"> <a href="/v/333" title="">"""
        val a = re.findAll(page).toList(); val b = re.scan(page).toList()
        assertEquals(a.map { it.value }, b.map { it.value })
        assertEquals(a.map { it.groupValues }, b.map { it.groupValues })
        assertEquals(a.map { it.range }, b.map { it.range })
        assertEquals(a.map { it.groups[3]?.value }, b.map { it.groups[3]?.value })
    }

    @Test fun `empty matches still move on`() {
        assertEquals(Regex("x*").findAll("abc").count(), Regex("x*").scan("abc").count())
    }
}

class XhamsterBase64Test {
    @Test fun `base64url cipher text decodes like the hex form`() {
        // Build a cipher text the way the hex form is built (generator 1, a seed, XOR), then base64url it.
        val url = "https://video.example.test/a/b/c.m3u8"
        val hex = dev.pfeed.source.tube.TubeSite.Xhamster.encipherForTest(url, algo = 1, seed = 123456789)
        val bytes = ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        val b64 = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        assertEquals(url, dev.pfeed.source.tube.TubeSite.Xhamster.decipher(hex))
        assertEquals(url, dev.pfeed.source.tube.TubeSite.Xhamster.decipherBase64(b64))
        // Anything that doesn't decode to a link is refused.
        org.junit.Assert.assertNull(dev.pfeed.source.tube.TubeSite.Xhamster.decipherBase64("not-a-cipher_text-at-all"))
    }
}
