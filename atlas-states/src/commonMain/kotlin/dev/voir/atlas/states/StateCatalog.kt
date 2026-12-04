package dev.voir.atlas.states

import dev.voir.atlas.CountryCode
import dev.voir.atlas.StateId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * The states of the countries an [dev.voir.atlas.Atlas] loaded them for, with lookups, ordering
 * and search.
 *
 * @param records Every loaded state, in data order.
 * @property countryCodes Countries whose states were loaded, in alpha-2 code order.
 * @param locales Translation locales the Atlas holds.
 */
public class StateCatalog internal constructor(
    records: List<State>,
    public val countryCodes: List<CountryCode>,
    locales: TranslationLocales,
) {
    /** States by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { state, locale -> state.name[locale] }, { it.id.value })

    /** States by country, each group in English alphabetical order. */
    private val byCountryCode by lazy { IdIndex.grouped(all) { it.countryCode.value } }

    /** Every loaded state in English alphabetical order. */
    public val all: List<State> get() = names.sorted(null)

    /**
     * Looks up a state by identifier.
     * @param id Identifier in any case, such as `US-DE`.
     * @return The state, or null when no loaded state has that identifier.
     */
    public operator fun get(id: String): State? = byId[id]

    /**
     * Looks up a state by identifier.
     * @param id State identifier.
     * @return The state, or null when no loaded state has that identifier.
     */
    public operator fun get(id: StateId): State? = byId[id.value]

    /**
     * Returns the states of a country.
     * @param countryCode ISO 3166-1 alpha-2 code in any case, such as `US`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The country's states; empty for a country without states.
     * @throws IllegalArgumentException When the country's states were not loaded.
     */
    public fun byCountry(countryCode: String, locale: String? = null): List<State> {
        require(countryCodes.any { it.value.equals(countryCode.trim(), ignoreCase = true) }) {
            "States of '$countryCode' are not installed; installed: ${countryCodes.joinToString()}."
        }
        val group = byCountryCode[countryCode].orEmpty()
        return if (locale == null) group else names.sortSubset(group, locale)
    }

    /**
     * Returns the states of a country.
     * @param countryCode Country code.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The country's states; empty for a country without states.
     * @throws IllegalArgumentException When the country's states were not loaded.
     */
    public fun byCountry(countryCode: CountryCode, locale: String? = null): List<State> =
        byCountry(countryCode.value, locale)

    /**
     * Returns every loaded state in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return States collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<State> = names.sorted(locale)

    /**
     * Finds loaded states by name in any locale or by code.
     *
     * Matching ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `bavaria` or `CA`.
     * @param limit Most results to return, or null for every match.
     * @return Matching states, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<State> =
        Ranking.search(all, query, limit, ::score) { it.id.value }

    /**
     * Scores a state against a query by its strongest matching field.
     * @param state State to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(state: State, query: SearchQuery): Int = maxOf(
        state.name.score(query, NAME_WEIGHT),
        query.score(state.code, CODE_WEIGHT),
    )

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100

        /** Weight of a code match. */
        const val CODE_WEIGHT = 70
    }
}
