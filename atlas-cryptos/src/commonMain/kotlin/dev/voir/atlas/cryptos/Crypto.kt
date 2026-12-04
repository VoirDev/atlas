package dev.voir.atlas.cryptos

import dev.voir.atlas.MediaAssetId

/**
 * A cryptocurrency.
 *
 * Names and descriptions are not translated. One instance exists per cryptocurrency in an
 * [dev.voir.atlas.Atlas]; compare them by [id].
 *
 * @property id Stable identifier, such as `btc`.
 * @property code Ticker symbol as the data spells it, such as `btc`.
 * @property name Name, such as `Bitcoin`.
 * @property description English description, or null when there is none.
 * @property websiteUrl Official website, or null when unknown.
 * @property introducedYear Year the coin or token launched.
 * @property decimalDigits Digits after the decimal separator in its smallest unit: 8 for bitcoin.
 * @property logoId Media asset of its logo, or null when it has none.
 * @property popularity Relative usage from 0 to 100; higher is more widely used.
 */
public class Crypto internal constructor(
    public val id: CryptoId,
    public val code: String,
    public val name: String,
    public val description: String?,
    public val websiteUrl: String?,
    public val introducedYear: Int,
    public val decimalDigits: Int,
    public val logoId: MediaAssetId?,
    public val popularity: Int,
) {
    /** @return `Crypto(btc)`. */
    override fun toString(): String = "Crypto($id)"
}
