package dev.voir.atlas.currencies

import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.FlagId
import dev.voir.atlas.LocalizedName
import kotlinx.datetime.LocalDate

/**
 * A national or supranational currency, as ISO 4217 defines it.
 *
 * One instance exists per currency in an [dev.voir.atlas.Atlas]; compare currencies by [code].
 *
 * @property code ISO 4217 alphabetic code, such as `USD`.
 * @property numericCode ISO 4217 numeric code, with leading zeros, such as `008`.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property nativeName Name in the currency's own language.
 * @property symbol Currency sign, such as `$`.
 * @property decimalDigits Digits after the decimal separator in the minor unit: 2 for cents.
 * @property popularity Relative usage from 0 to 100; higher is more widely used.
 * @property year Year the currency was introduced, or null when unknown.
 * @property introducedDate Date the currency was introduced, or null when unknown.
 * @property isObsolete Whether the currency is no longer issued.
 * @property obsoleteAt Date the currency stopped being issued, or null when unknown or still issued.
 * @property replacedBy Currency that replaced this one, or null.
 * @property flagId Flag shown for the currency.
 */
public class Currency internal constructor(
    public val code: CurrencyCode,
    public val numericCode: String,
    public val name: LocalizedName,
    public val nativeName: String,
    public val symbol: String,
    public val decimalDigits: Int,
    public val popularity: Int,
    public val year: Int?,
    public val introducedDate: LocalDate?,
    public val isObsolete: Boolean,
    public val obsoleteAt: LocalDate?,
    public val replacedBy: CurrencyCode?,
    public val flagId: FlagId,
) {
    /** @return `Currency(USD)`. */
    override fun toString(): String = "Currency($code)"
}
