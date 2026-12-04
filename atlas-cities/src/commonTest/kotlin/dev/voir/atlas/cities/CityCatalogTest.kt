package dev.voir.atlas.cities

import dev.voir.atlas.Atlas
import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.StateId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CityCatalogTest {
    private val cities = Atlas { install(Cities.forCountries("DE")) }.cities

    @Test
    fun `only the selected countries load`() {
        assertEquals(listOf(CountryCode("DE")), cities.countryCodes)
        assertEquals(7104, cities.all.size)
    }

    @Test
    fun `a city is found by identifier`() {
        val munich = requireNotNull(cities[27540])

        assertEquals("Munich", munich.name.base)
        assertEquals(StateId("DE-BY"), munich.stateId)
        assertEquals(CountryCode("DE"), munich.countryCode)
        assertEquals(Coordinates(48.13743, 11.57549), munich.coordinates)
        assertSame(munich, cities[CityId(27540)])
        assertNull(cities[111974])
    }

    @Test
    fun `cities are grouped by state`() {
        val bavarian = cities.byState("de-by")

        assertEquals(1757, bavarian.size)
        assertTrue(cities[27540] in bavarian)
        assertEquals(7104, cities.byCountry("DE").size)
    }

    @Test
    fun `reading a country that was not selected fails`() {
        assertFailsWith<IllegalArgumentException> { cities.byCountry("US") }
        assertFailsWith<IllegalArgumentException> { cities.byState("US-DE") }
    }

    @Test
    fun `translated names load`() {
        val russia = Atlas {
            install(Cities.forCountries("RU"))
            locales("ko")
        }.cities

        assertEquals("지르노프스크", russia[146941]?.name?.get("ko"))
    }

    @Test
    fun `search finds names`() {
        assertEquals(27540, cities.search("munich").first().id.value)
    }
}
