package dev.voir.atlas.cryptos.wire

import kotlinx.serialization.Serializable

/**
 * Every cryptocurrency, as `atlas-cryptos` encodes them.
 * @property cryptos Cryptocurrencies in `data/cryptos.json` order.
 */
@Serializable
internal class CryptosWire(
    val cryptos: List<CryptoWire> = emptyList(),
)

/**
 * One record of `data/cryptos.json`.
 * @property id Stable identifier.
 * @property code Ticker symbol.
 * @property name Name.
 * @property description English description, when known.
 * @property websiteUrl Official website, when known.
 * @property introducedYear Year the coin launched.
 * @property decimalDigits Digits of its smallest unit.
 * @property logoId Media asset of its logo, when it has one.
 * @property popularity Relative usage, 0 to 100.
 */
@Serializable
internal class CryptoWire(
    val id: String,
    val code: String,
    val name: String,
    val description: String? = null,
    val websiteUrl: String? = null,
    val introducedYear: Int,
    val decimalDigits: Int,
    val logoId: String? = null,
    val popularity: Int,
)
