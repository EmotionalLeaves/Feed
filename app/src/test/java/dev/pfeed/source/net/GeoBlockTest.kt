package dev.pfeed.source.net

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoBlockTest {
    private fun answer(code: Int, body: String) = Response.Builder()
        .request(Request.Builder().url("https://example-site.com/newest/").build())
        .protocol(Protocol.HTTP_1_1).code(code).message("x").header("Content-Type", "text/html; charset=utf-8")
        .body(body.toResponseBody("text/html".toMediaType()))
        .build()

    @Test fun goneThatNamesYourStateIsAPlaceBlock() {
        GeoBlock.clear("example-site.com")
        GeoBlock.inspect("example-site.com", answer(410, "<html>This site is not available in your state.</html>"), viaProxy = false)
        assertTrue(GeoBlock.isBlocked("example-site.com"))
        GeoBlock.clear("example-site.com")
    }

    @Test fun plainGoneIsNot() {
        GeoBlock.clear("other-site.com")
        GeoBlock.inspect("other-site.com", answer(410, "<html>Gallery removed</html>"), viaProxy = false)
        assertFalse(GeoBlock.isBlocked("other-site.com"))
    }
}
