package dev.pfeed

import dev.pfeed.source.parse.MediaTypes
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class BooruDateTest {
    @Test fun gelbooruDates() = assertEquals(Instant.parse("2026-12-17T11:43:06Z"), MediaTypes.parseDate("Thu Dec 17 05:43:06 -0600 2026"))
    @Test fun moebooruEpochSeconds() = assertEquals(Instant.ofEpochSecond(1797544105), MediaTypes.parseDate("1797544105"))
    @Test fun epochMillis() = assertEquals(Instant.ofEpochMilli(1797544105123), MediaTypes.parseDate("1797544105123"))
    @Test fun isoStillWorks() = assertEquals(Instant.parse("2026-12-17T11:43:06Z"), MediaTypes.parseDate("2026-12-17T11:43:06Z"))
}
