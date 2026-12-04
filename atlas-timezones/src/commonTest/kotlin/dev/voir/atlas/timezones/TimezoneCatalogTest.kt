package dev.voir.atlas.timezones

import dev.voir.atlas.Atlas
import dev.voir.atlas.TimezoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class TimezoneCatalogTest {
    private val timezones = Atlas { install(Timezones) }.timezones

    @Test
    fun `every bundled time zone loads from west to east`() {
        assertEquals(418, timezones.all.size)
        assertEquals(
            listOf("Pacific/Midway", "Pacific/Niue", "Pacific/Pago_Pago"),
            timezones.all.take(3).map { it.id.value },
        )
        assertEquals("Pacific/Kiritimati", timezones.all.last().id.value)
    }

    @Test
    fun `a time zone is found by IANA name in any case`() {
        val paris = requireNotNull(timezones["Europe/Paris"])

        assertEquals(1.hours, paris.utcOffset)
        assertEquals("UTC+01:00", paris.utcOffsetName)
        assertEquals("CET", paris.abbreviation)
        assertEquals("Paris", paris.exemplarCity)
        assertEquals("Mitteleuropäische Normalzeit", paris.name["de"])
        assertSame(paris, timezones["europe/paris"])
        assertSame(paris, timezones[TimezoneId("Europe/Paris")])
        assertNull(timezones["Mars/Olympus"])
    }

    @Test
    fun `offsets keep their minutes`() {
        assertEquals(5.hours + 45.minutes, timezones["Asia/Kathmandu"]?.utcOffset)
    }

    @Test
    fun `search finds names identifiers and abbreviations`() {
        assertEquals("Europe/Paris", timezones.search("europe/paris").first().id.value)
        assertEquals("CET", timezones.search("cet").first().abbreviation)
    }
}
