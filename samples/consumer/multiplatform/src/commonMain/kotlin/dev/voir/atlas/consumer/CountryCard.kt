package dev.voir.atlas.consumer

import dev.voir.atlas.Atlas
import dev.voir.atlas.cities.Cities
import dev.voir.atlas.cities.cities
import dev.voir.atlas.countries.Countries
import dev.voir.atlas.countries.countries
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.currencies.currencies
import dev.voir.atlas.media.Flags
import dev.voir.atlas.media.flags

/** The Atlas shared code builds once, with the datasets it reads. */
val atlas: Atlas = Atlas {
    install(Countries)
    install(Currencies)
    install(Cities.forCountries("DE", "FR"))
    install(Flags)
    locales("en", "de")
}

/**
 * One line describing a country, read from several datasets.
 * @param countryCode ISO 3166-1 alpha-2 code.
 * @param locale Locale to name things in.
 * @return The country's flag emoji, name, main currency and number of loaded cities, or `null`
 *   when the code names no country.
 */
fun countryCard(countryCode: String, locale: String): String? {
    val country = atlas.countries[countryCode] ?: return null
    val currency = country.currencyCodes.firstOrNull()?.let { atlas.currencies[it] }
    val flag = atlas.flags[countryCode.lowercase()]?.emoji.orEmpty()
    val cities = if (country.code in atlas.cities.countryCodes) atlas.cities.byCountry(country.code).size else 0
    return "$flag ${country.name[locale]} · ${currency?.code?.value} · $cities cities"
}
