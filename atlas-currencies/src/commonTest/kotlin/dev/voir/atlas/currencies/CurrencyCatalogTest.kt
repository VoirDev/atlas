package dev.voir.atlas.currencies

import dev.voir.atlas.Atlas
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.DatasetNotInstalledException
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CurrencyCatalogTest {
    private val currencies = Atlas { install(Currencies) }.currencies

    @Test
    fun `every bundled currency loads`() {
        assertEquals(155, currencies.all.size)
    }

    @Test
    fun `a currency is found by alphabetic or numeric code in any case`() {
        val dollar = currencies["USD"]

        assertEquals("United States dollar", dollar?.name?.base)
        assertSame(dollar, currencies["usd"])
        assertSame(dollar, currencies["840"])
        assertSame(dollar, currencies[CurrencyCode("USD")])
        assertNull(currencies["XXX"])
    }

    @Test
    fun `the list opens on the most popular currencies`() {
        assertEquals(listOf("USD", "EUR", "JPY", "GBP"), currencies.all.take(4).map { it.code.value })
    }

    @Test
    fun `fields decode from the data`() {
        val yen = requireNotNull(currencies["JPY"])

        assertEquals("392", yen.numericCode)
        assertEquals("¥", yen.symbol)
        assertEquals(0, yen.decimalDigits)
        assertEquals("Japanischer Yen", yen.name["de"])
        assertEquals("日本円", yen.name["ja"])
    }

    @Test
    fun `an obsolete currency is included and points at its replacement`() {
        val zimbabwe = requireNotNull(currencies["ZWL"])

        assertTrue(zimbabwe.isObsolete)
        assertEquals(LocalDate(2024, 8, 31), zimbabwe.obsoleteAt)
        assertEquals(CurrencyCode("ZWG"), zimbabwe.replacedBy)
        assertTrue(zimbabwe in currencies.all)
    }

    @Test
    fun `search ranks by relevance then popularity`() {
        assertEquals("USD", currencies.search("dollar").first().code.value)
        assertEquals("EUR", currencies.search("eur").first().code.value)
        assertEquals("EUR", currencies.search("€").first().code.value)
    }

    @Test
    fun `search matches translated names and typos`() {
        assertEquals("USD", currencies.search("Доллар США").first().code.value)
        assertEquals("JPY", currencies.search("japanese yne").first().code.value)
    }

    @Test
    fun `search honours a limit`() {
        assertEquals(3, currencies.search("dollar", limit = 3).size)
        assertTrue(currencies.search("   ").isEmpty())
        assertFailsWith<IllegalArgumentException> { currencies.search("dollar", limit = -1) }
    }

    @Test
    fun `names sort in the reader's language`() {
        val german = currencies.sortedByName("de").map { it.name["de"] }

        assertEquals(german.size, 155)
        assertTrue(german.indexOf("Japanischer Yen") < german.indexOf("US-Dollar"))
    }

    @Test
    fun `translations outside the selected locales are dropped`() {
        val germanOnly = Atlas {
            install(Currencies)
            locales("de")
        }.currencies

        assertEquals("US-Dollar", germanOnly["USD"]?.name?.get("de"))
        assertEquals("United States dollar", germanOnly["USD"]?.name?.get("ru"))
    }

    @Test
    fun `reading currencies without installing them fails`() {
        val error = assertFailsWith<DatasetNotInstalledException> { Atlas {}.currencies }

        assertEquals("currencies", error.datasetName)
    }
}
