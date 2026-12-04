package dev.voir.atlas.countries.wire

import kotlinx.serialization.Serializable

/**
 * Every country, as `atlas-countries` encodes them.
 * @property countries Countries in alpha-2 code order.
 */
@Serializable
internal class CountriesWire(
    val countries: List<CountryWire> = emptyList(),
)

/**
 * The country fields of one `data/countries/<code>/data.json`; its `states` go to `atlas-states`.
 * @property id ISO 3166-1 alpha-2 code.
 * @property name English name.
 * @property aliases Other English names.
 * @property nativeName Name in the country's own language.
 * @property iso3 ISO 3166-1 alpha-3 code.
 * @property numericCode ISO 3166-1 numeric code.
 * @property phoneCode International calling code, without `+`.
 * @property tld Country-code top-level domain.
 * @property latitude Latitude of the country's centre, in degrees.
 * @property longitude Longitude of the country's centre, in degrees.
 * @property flagId Flag of the country.
 * @property regionId Region the country lies in.
 * @property subregionId Subregion the country lies in.
 * @property currencyIds Currencies in use.
 * @property timezoneIds Time zones in use.
 * @property officialLanguageIds Official languages.
 * @property otherLanguageIds Other widely spoken languages.
 * @property translations Names and aliases in translation locales.
 */
@Serializable
internal class CountryWire(
    val id: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val nativeName: String,
    val iso3: String,
    val numericCode: String,
    val phoneCode: String,
    val tld: String,
    val latitude: Double,
    val longitude: Double,
    val flagId: String,
    val regionId: String,
    val subregionId: String,
    val currencyIds: List<String> = emptyList(),
    val timezoneIds: List<String> = emptyList(),
    val officialLanguageIds: List<String> = emptyList(),
    val otherLanguageIds: List<String> = emptyList(),
    val translations: List<CountryTranslationWire> = emptyList(),
)

/**
 * A country's name and aliases in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 * @property aliases Other names in that locale.
 */
@Serializable
internal class CountryTranslationWire(
    val locale: String,
    val name: String,
    val aliases: List<String> = emptyList(),
)
