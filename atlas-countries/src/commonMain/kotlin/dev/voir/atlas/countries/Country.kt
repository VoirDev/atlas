package dev.voir.atlas.countries

import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.FlagId
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.LocalizedName
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId
import dev.voir.atlas.TimezoneId

/**
 * A country or territory, as ISO 3166-1 defines it.
 *
 * Related records are referenced by identifier; install their datasets to read them. One instance
 * exists per country in an [dev.voir.atlas.Atlas]; compare countries by [code].
 *
 * @property code ISO 3166-1 alpha-2 code, such as `DE`.
 * @property alpha3Code ISO 3166-1 alpha-3 code, such as `DEU`.
 * @property numericCode ISO 3166-1 numeric code, with leading zeros, such as `276`.
 * @property name Name and aliases, such as `USA`, in English and in every translation locale the
 *   Atlas holds.
 * @property nativeName Name in the country's own language, such as `Deutschland`.
 * @property phoneCode International calling code without `+`, such as `49`.
 * @property topLevelDomain Country-code top-level domain, such as `.de`.
 * @property coordinates Approximate centre of the country.
 * @property flagId Flag of the country.
 * @property regionId Region the country lies in.
 * @property subregionId Subregion the country lies in.
 * @property currencyCodes Currencies in use, main currency first.
 * @property timezoneIds Time zones in use.
 * @property officialLanguageCodes Official languages.
 * @property otherLanguageCodes Other widely spoken languages.
 */
public class Country internal constructor(
    public val code: CountryCode,
    public val alpha3Code: String,
    public val numericCode: String,
    public val name: LocalizedName,
    public val nativeName: String,
    public val phoneCode: String,
    public val topLevelDomain: String,
    public val coordinates: Coordinates,
    public val flagId: FlagId,
    public val regionId: RegionId,
    public val subregionId: SubregionId,
    public val currencyCodes: List<CurrencyCode>,
    public val timezoneIds: List<TimezoneId>,
    public val officialLanguageCodes: List<LanguageCode>,
    public val otherLanguageCodes: List<LanguageCode>,
) {
    /** @return `Country(DE)`. */
    override fun toString(): String = "Country($code)"
}
