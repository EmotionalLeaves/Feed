package dev.pfeed

import dev.pfeed.domain.model.AuthContext
import dev.pfeed.domain.model.AuthResult
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.Page
import dev.pfeed.source.SourceException
import dev.pfeed.source.net.CachingAdapter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

/** A source whose search follows the same rule as Reddit's: while resting, no network at all. */
private class RateLimitedSource : CachingAdapter() {
    override val id = "rl"
    override val displayName = "Rate limited"
    override val requiresAuth = false
    val requests = AtomicInteger()
    override suspend fun authenticate(ctx: AuthContext) = AuthResult.NotRequired
    override suspend fun entries() = listOf("a")
    override fun groupOf(entry: String) = "site"
    override suspend fun fetchEntryPage(entry: String, token: String?): EntryPage = EntryPage(emptyList(), null)

    override suspend fun search(query: String, cursor: String?): Page<MediaItem> {
        if (isResting("site")) return Page(emptyList(), null)
        requests.incrementAndGet()
        restAfterRateLimit("site") // the site answered 429
        throw SourceException(id, "site is rate-limiting", httpCode = 429)
    }

    fun advance(ms: Long) { val base = clock(); clock = { base + ms } }
}

class RateLimitRestTest {
    @Test
    fun `a rate-limited site is asked once, then left alone until its rest is over`() = runBlocking {
        val s = RateLimitedSource()
        runCatching { s.search("pov", null) }
        assertEquals(listOf("site"), s.restingGroups())
        repeat(5) { s.search("pov", null) }
        assertEquals("no requests while resting", 1, s.requests.get())
        s.advance(4 * 60_000L)
        assertTrue(s.restingGroups().isEmpty())
        runCatching { s.search("pov", null) }
        assertEquals(2, s.requests.get())
    }
}

class AllRestingTest {
    @Test
    fun `a source whose only site is rate-limited reports minutes until it is tried again`() = runBlocking {
        val s = RateLimitedSource()
        org.junit.Assert.assertNull(s.allRestingForMinutes())
        runCatching { s.search("pov", null) }
        val min = s.allRestingForMinutes()
        org.junit.Assert.assertNotNull(min)
        assertTrue(min!! in 1L..10L)
        s.advance(4 * 60_000L)
        org.junit.Assert.assertNull(s.allRestingForMinutes())
    }
}
