package dev.voir.atlas.states

import dev.voir.atlas.Atlas
import dev.voir.atlas.CountryCode
import dev.voir.atlas.StateId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class StateCatalogTest {
    private val states = Atlas { install(States.forCountries("us", "DE")) }.states

    @Test
    fun `only the selected countries load`() {
        assertEquals(listOf(CountryCode("DE"), CountryCode("US")), states.countryCodes)
        assertEquals(57, states.byCountry("US").size)
        assertEquals(73, states.all.size)
    }

    @Test
    fun `a state is found by identifier in any case`() {
        val bavaria = requireNotNull(states["DE-BY"])

        assertEquals("Bavaria", bavaria.name.base)
        assertEquals("BY", bavaria.code)
        assertEquals("land", bavaria.type)
        assertEquals(CountryCode("DE"), bavaria.countryCode)
        assertNotNull(bavaria.coordinates)
        assertSame(bavaria, states["de-by"])
        assertSame(bavaria, states[StateId("DE-BY")])
        assertNull(states["FR-IDF"])
    }

    @Test
    fun `reading a country that was not selected fails`() {
        assertFailsWith<IllegalArgumentException> { states.byCountry("FR") }
    }

    @Test
    fun `a state without a known centre has no coordinates`() {
        val antigua = Atlas { install(States.forCountries("AG")) }.states

        assertNull(antigua["AG-07"]?.coordinates)
    }

    @Test
    fun `a country without states loads none`() {
        assertTrue(Atlas { install(States.forCountries("AQ")) }.states.byCountry("AQ").isEmpty())
    }

    @Test
    fun `every country can be selected`() {
        assertEquals(5060, Atlas { install(States.forAllCountries()) }.states.all.size)
    }

    @Test
    fun `an unknown or empty selection fails`() {
        assertFailsWith<IllegalArgumentException> { Atlas { install(States.forCountries("ZZ")) } }
        assertFailsWith<IllegalArgumentException> { States.forCountries(emptyList()) }
        assertFailsWith<IllegalArgumentException> { States.forCountries("USA") }
    }

    @Test
    fun `search finds names and codes`() {
        assertEquals("DE-BY", states.search("bavaria").first().id.value)
        assertEquals("US-CA", states.search("california").first().id.value)
    }
}
