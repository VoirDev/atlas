package dev.voir.atlas.countries

import dev.voir.atlas.Atlas
import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId
import dev.voir.atlas.TimezoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CountryCatalogTest {
    private val countries = Atlas { install(Countries) }.countries

    @Test
    fun `every bundled country loads`() {
        assertEquals(250, countries.all.size)
    }

    @Test
    fun `a country is found by any ISO code in any case`() {
        val germany = countries["DE"]

        assertSame(germany, countries["de"])
        assertSame(germany, countries["DEU"])
        assertSame(germany, countries["276"])
        assertSame(germany, countries[CountryCode("DE")])
        assertNull(countries["ZZ"])
    }

    @Test
    fun `fields decode from the data`() {
        val germany = requireNotNull(countries["DE"])

        assertEquals("Germany", germany.name.base)
        assertEquals("Deutschland", germany.name["de"])
        assertEquals(listOf("BRD", "Bundesrepublik Deutschland", "BR Deutschland"), germany.name.aliases("de"))
        assertEquals("49", germany.phoneCode)
        assertEquals(".de", germany.topLevelDomain)
        assertEquals(Coordinates(51.0, 9.0), germany.coordinates)
        assertEquals(RegionId("europe"), germany.regionId)
        assertEquals(SubregionId("western-europe"), germany.subregionId)
        assertEquals(listOf(CurrencyCode("EUR")), germany.currencyCodes)
        assertEquals(listOf(LanguageCode("de")), germany.officialLanguageCodes)
        assertEquals(listOf(TimezoneId("Europe/Berlin"), TimezoneId("Europe/Busingen")), germany.timezoneIds)
    }

    @Test
    fun `countries are related to other datasets by identifier`() {
        assertEquals(36, countries.byCurrency("EUR").size)
        assertEquals(
            listOf("AT", "BE", "DK", "DE", "LI", "LU", "NA", "CH"),
            countries.byLanguage(LanguageCode("de")).map { it.code.value },
        )
        assertTrue(countries["DE"] in countries.byRegion("europe"))
        assertTrue(countries["DE"] in countries.bySubregion("western-europe"))
        assertEquals(listOf("DE"), countries.byTimezone("Europe/Berlin").map { it.code.value })
        assertTrue(countries.byCurrency("XYZ").isEmpty())
    }

    @Test
    fun `relations sort in the reader's language`() {
        val german = countries.byLanguage("de", locale = "de").map { it.name["de"] }

        assertEquals("Belgien", german[0])
        assertEquals("Schweiz", german.last())
    }

    @Test
    fun `search ranks names above aliases and codes`() {
        assertEquals("US", countries.search("usa").first().code.value)
        assertEquals("CZ", countries.search("czech republic").first().code.value)
        assertEquals("DE", countries.search("deutschland").first().code.value)
        assertEquals("DE", countries.search("deu").first().code.value)
        assertTrue(countries["DE"] in countries.search(".de"))
    }
}
