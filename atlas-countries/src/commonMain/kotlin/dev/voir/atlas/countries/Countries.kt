package dev.voir.atlas.countries

import dev.voir.atlas.Atlas
import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.FlagId
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId
import dev.voir.atlas.TimezoneId
import dev.voir.atlas.countries.wire.CountriesWire
import dev.voir.atlas.countries.wire.CountryWire
import dev.voir.atlas.index.EncodedData
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The country dataset: every ISO 3166-1 country with localized names, codes and relations.
 *
 * Installing it loads every country. Their states and cities are separate datasets, loaded only for
 * the countries an application selects.
 *
 * ```
 * val atlas = Atlas { install(Countries) }
 * atlas.countries["DE"]
 * ```
 */
public object Countries : Dataset<CountryCatalog>, DatasetInstallation<CountryCatalog> {
    override val name: String = "countries"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<CountryCatalog> get() = this

    override fun load(context: DatasetContext): CountryCatalog {
        val wire = ProtoBuf.decodeFromByteArray<CountriesWire>(EncodedData.decode(CountriesEncoded.chunks))
        return CountryCatalog(wire.countries.map { it.toCountry(context) }, context.locales)
    }

    /**
     * Builds a country from its wire form.
     * @param context Selects the translations to keep.
     * @return The country.
     */
    private fun CountryWire.toCountry(context: DatasetContext): Country = Country(
        code = CountryCode(id),
        alpha3Code = iso3,
        numericCode = numericCode,
        name = context.localizedName(
            base = name,
            translations = translations.map { it.locale to it.name },
            baseAliases = aliases,
            translatedAliases = translations.map { it.locale to it.aliases },
        ),
        nativeName = nativeName,
        phoneCode = phoneCode,
        topLevelDomain = tld,
        coordinates = Coordinates(latitude, longitude),
        flagId = FlagId(flagId),
        regionId = RegionId(regionId),
        subregionId = SubregionId(subregionId),
        currencyCodes = currencyIds.map(::CurrencyCode),
        timezoneIds = timezoneIds.map(::TimezoneId),
        officialLanguageCodes = officialLanguageIds.map(::LanguageCode),
        otherLanguageCodes = otherLanguageIds.map(::LanguageCode),
    )
}

/**
 * Countries installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Countries] was not installed.
 */
public val Atlas.countries: CountryCatalog get() = this[Countries]
