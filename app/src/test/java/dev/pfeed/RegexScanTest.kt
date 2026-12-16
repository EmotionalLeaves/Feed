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

