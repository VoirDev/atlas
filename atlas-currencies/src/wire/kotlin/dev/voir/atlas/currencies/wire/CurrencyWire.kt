package dev.voir.atlas.currencies.wire

import kotlinx.serialization.Serializable

/**
 * Every currency, as `atlas-currencies` encodes them.
 * @property currencies Currencies in `data/currencies.json` order.
 */
@Serializable
internal class CurrenciesWire(
    val currencies: List<CurrencyWire> = emptyList(),
)

/**
 * One record of `data/currencies.json`.
 *
 * Parsed strictly from the JSON at build time and decoded from ProtoBuf at runtime, so its fields
 * are exactly the file's fields.
 *
 * @property id ISO 4217 alphabetic code.
 * @property isoNumeric ISO 4217 numeric code.
 * @property name English name.
 * @property nativeName Name in the currency's own language.
 * @property year Year the currency was introduced, when known.
 * @property introducedDate ISO 8601 date the currency was introduced, when known.
 * @property obsolete Whether the currency is no longer issued.
 * @property obsoleteAt ISO 8601 date the currency stopped being issued, when known.
 * @property replacedBy Code of the currency that replaced it.
 * @property symbol Currency sign.
 * @property flagId Flag shown for the currency.
 * @property translations Names in translation locales.
 * @property decimalDigits Digits after the decimal separator in its minor unit.
 * @property popularity Relative usage, 0 to 100.
 */
@Serializable
internal class CurrencyWire(
    val id: String,
    val isoNumeric: String,
    val name: String,
    val nativeName: String,
    val year: Int? = null,
    val introducedDate: String? = null,
    val obsolete: Boolean,
    val obsoleteAt: String? = null,
    val replacedBy: String? = null,
    val symbol: String,
    val flagId: String,
    val translations: List<CurrencyTranslationWire> = emptyList(),
    val decimalDigits: Int,
    val popularity: Int,
)

/**
 * A currency's name in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 */
@Serializable
internal class CurrencyTranslationWire(
    val locale: String,
    val name: String,
)
