package dev.voir.atlas.cryptos

import dev.voir.atlas.Atlas
import dev.voir.atlas.MediaAssetId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class CryptoCatalogTest {
    private val cryptos = Atlas { install(Cryptos) }.cryptos

    @Test
    fun `every bundled cryptocurrency loads most popular first`() {
        assertEquals(250, cryptos.all.size)
        assertEquals(listOf("btc", "eth", "usdt", "usdc"), cryptos.all.take(4).map { it.id.value })
    }

    @Test
    fun `a cryptocurrency is found by identifier or code in any case`() {
        val bitcoin = requireNotNull(cryptos["BTC"])

        assertEquals("Bitcoin", bitcoin.name)
        assertEquals(8, bitcoin.decimalDigits)
        assertEquals(2009, bitcoin.introducedYear)
        assertEquals(MediaAssetId("crypto-btc-square"), bitcoin.logoId)
        assertSame(bitcoin, cryptos[CryptoId("btc")])
        assertSame(cryptos["binance-life"], cryptos["币安人生"])
        assertNull(cryptos["nope"])
    }

    @Test
    fun `search ranks by relevance then popularity`() {
        assertEquals("btc", cryptos.search("bitcoin").first().id.value)
        assertEquals("eth", cryptos.search("eth").first().id.value)
        assertEquals(2, cryptos.search("coin", limit = 2).size)
    }
}
