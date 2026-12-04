package dev.voir.atlas.cities

import dev.voir.atlas.CountryCode
import dev.voir.atlas.StateId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking

/**
 * The cities of the countries an [dev.voir.atlas.Atlas] loaded them for, with lookups, ordering
 * and search.
 *
 * Orderings and groupings are built on first use, so an Atlas holding many cities starts without
 * sorting them.
 *
 * @param records Every loaded city, in data order.
 * @property countryCodes Countries whose cities were loaded, in alpha-2 code order.
 * @param locales Translation locales the Atlas holds.
 */
public class CityCatalog internal constructor(
    records: List<City>,
    public val countryCodes: List<CountryCode>,
    locales: TranslationLocales,
) {
    /** Cities by identifier. */
    private val byId: Map<Int, City> = records.associateBy { it.id.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { city, locale -> city.name[locale] }, { it.id.toString() })

    /** Cities by country, each group in English alphabetical order. */
    private val byCountryCode by lazy { IdIndex.grouped(all) { it.countryCode.value } }

    /** Cities by state, each group in English alphabetical order. */
    private val byStateId by lazy { IdIndex.grouped(all) { it.stateId.value } }

    /** Every loaded city in English alphabetical order. */
    public val all: List<City> get() = names.sorted(null)

    /**
     * Looks up a city by identifier.
     * @param id Numeric identifier.
     * @return The city, or null when no loaded city has that identifier.
     */
    public operator fun get(id: Int): City? = byId[id]

    /**
     * Looks up a city by identifier.
     * @param id City identifier.
     * @return The city, or null when no loaded city has that identifier.
     */
    public operator fun get(id: CityId): City? = byId[id.value]

    /**
     * Returns the cities of a country.
     * @param countryCode ISO 3166-1 alpha-2 code in any case, such as `US`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The country's cities; empty for a country without cities.
     * @throws IllegalArgumentException When the country's cities were not loaded.
     */
    public fun byCountry(countryCode: String, locale: String? = null): List<City> {
        requireInstalled(countryCode)
        return inOrder(byCountryCode[countryCode].orEmpty(), locale)
    }

    /**
     * Returns the cities of a country.
     * @param countryCode Country code.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The country's cities; empty for a country without cities.
     * @throws IllegalArgumentException When the country's cities were not loaded.
     */
    public fun byCountry(countryCode: CountryCode, locale: String? = null): List<City> =
        byCountry(countryCode.value, locale)

    /**
     * Returns the cities of a state.
     * @param stateId State identifier in any case, such as `US-DE`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The state's cities; empty for a state without cities.
     * @throws IllegalArgumentException When the cities of the state's country were not loaded.
     */
    public fun byState(stateId: String, locale: String? = null): List<City> {
        requireInstalled(stateId.trim().substringBefore('-'))
        return inOrder(byStateId[stateId].orEmpty(), locale)
    }

    /**
     * Returns the cities of a state.
     * @param stateId State identifier.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The state's cities; empty for a state without cities.
     * @throws IllegalArgumentException When the cities of the state's country were not loaded.
     */
    public fun byState(stateId: StateId, locale: String? = null): List<City> = byState(stateId.value, locale)

    /**
     * Returns every loaded city in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Cities collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<City> = names.sorted(locale)

    /**
     * Finds loaded cities by name in any locale.
     *
     * Matching ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `münchen`.
     * @param limit Most results to return, or null for every match.
     * @return Matching cities, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<City> =
        Ranking.search(all, query, limit, { city, prepared -> city.name.score(prepared, NAME_WEIGHT) }) { it.id.value }

    /**
     * Fails unless a country's cities were loaded.
     * @param countryCode Alpha-2 code in any case.
     * @throws IllegalArgumentException When the country's cities were not loaded.
     */
    private fun requireInstalled(countryCode: String) {
        require(countryCodes.any { it.value.equals(countryCode.trim(), ignoreCase = true) }) {
            "Cities of '$countryCode' are not installed; installed: ${countryCodes.joinToString()}."
        }
    }

    /**
     * Orders a group, already in English order, for a locale.
     * @param group Cities in English alphabetical order.
     * @param locale Locale tag, or null for English.
     * @return The group in that locale's alphabetical order.
     */
    private fun inOrder(group: List<City>, locale: String?): List<City> =
        if (locale == null) group else names.sortSubset(group, locale)

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100
    }
}
