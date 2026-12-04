package dev.voir.atlas.centralbanks

import dev.voir.atlas.Atlas
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CentralBankCatalogTest {
    private val banks = Atlas { install(CentralBanks) }.centralBanks

    @Test
    fun `every bundled bank loads`() {
        assertEquals(182, banks.all.size)
    }

    @Test
    fun `a bank is found by identifier`() {
        val bundesbank = requireNotNull(banks["deutsche-bundesbank"])

        assertEquals(1957, bundesbank.establishmentYear)
        assertEquals(listOf(CountryCode("DE")), bundesbank.countryCodes)
        assertEquals(listOf(CurrencyCode("EUR")), bundesbank.currencyCodes)
        assertSame(bundesbank, banks[CentralBankId("deutsche-bundesbank")])
        assertNull(banks["bank-of-atlantis"])
    }

    @Test
    fun `banks are related to countries and currencies`() {
        assertEquals(listOf("federal-reserve"), banks.byCountry("us").map { it.id.value })
        assertEquals(22, banks.byCurrency(CurrencyCode("EUR")).size)
        assertTrue(banks.byCountry("ZZ").isEmpty())
    }

    @Test
    fun `search finds names`() {
        assertEquals("deutsche-bundesbank", banks.search("bundesbank").first().id.value)
    }
}
