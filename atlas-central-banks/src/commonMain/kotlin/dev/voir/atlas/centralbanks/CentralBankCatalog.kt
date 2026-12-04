package dev.voir.atlas.centralbanks

import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every central bank an [dev.voir.atlas.Atlas] holds, with lookups, relations and search.
 *
 * @param records Every central bank, in data order.
 * @param locales Translation locales the Atlas holds; bank names are English only.
 */
public class CentralBankCatalog internal constructor(
    records: List<CentralBank>,
    locales: TranslationLocales,
) {
    /** Banks by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** English alphabetical ordering. */
    private val names = LocalizedIndex(records, locales, { bank, _ -> bank.name }, { it.id.value })

    /** Banks by country served, each group in alphabetical order. */
    private val byCountryCode by lazy { IdIndex.groupedByEach(all) { bank -> bank.countryCodes.map { it.value } } }

    /** Banks by currency issued, each group in alphabetical order. */
    private val byCurrencyCode by lazy { IdIndex.groupedByEach(all) { bank -> bank.currencyCodes.map { it.value } } }

    /** Every central bank in alphabetical order of its name. */
    public val all: List<CentralBank> get() = names.sorted(null)

    /**
     * Looks up a central bank by identifier.
     * @param id Identifier in any case, such as `european-central-bank`.
     * @return The bank, or null when no bank has that identifier.
     */
    public operator fun get(id: String): CentralBank? = byId[id]

    /**
     * Looks up a central bank by identifier.
     * @param id Bank identifier.
     * @return The bank, or null when no bank has that identifier.
     */
    public operator fun get(id: CentralBankId): CentralBank? = byId[id.value]

    /**
     * Returns the central banks serving a country.
     * @param countryCode ISO 3166-1 alpha-2 code in any case, such as `DE`.
     * @return Banks in alphabetical order; empty when none serves that country.
     */
    public fun byCountry(countryCode: String): List<CentralBank> = byCountryCode[countryCode].orEmpty()

    /**
     * Returns the central banks serving a country.
     * @param countryCode Country code.
     * @return Banks in alphabetical order; empty when none serves that country.
     */
    public fun byCountry(countryCode: CountryCode): List<CentralBank> = byCountry(countryCode.value)

    /**
     * Returns the central banks issuing a currency.
     * @param currencyCode ISO 4217 alphabetic code in any case, such as `EUR`.
     * @return Banks in alphabetical order; empty when none issues that currency.
     */
    public fun byCurrency(currencyCode: String): List<CentralBank> = byCurrencyCode[currencyCode].orEmpty()

    /**
     * Returns the central banks issuing a currency.
     * @param currencyCode Currency code.
     * @return Banks in alphabetical order; empty when none issues that currency.
     */
    public fun byCurrency(currencyCode: CurrencyCode): List<CentralBank> = byCurrency(currencyCode.value)

    /**
     * Finds central banks by English or native name.
     *
     * Matching ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `bundesbank`.
     * @param limit Most results to return, or null for every match.
     * @return Matching banks, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<CentralBank> =
        Ranking.search(all, query, limit, ::score) { it.id.value }

    /**
     * Scores a bank against a query by its strongest matching field.
     * @param bank Bank to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(bank: CentralBank, query: SearchQuery): Int = maxOf(
        query.score(bank.name, NAME_WEIGHT),
        query.score(bank.nativeName, NATIVE_NAME_WEIGHT),
    )

    private companion object {
        /** Weight of an English name match. */
        const val NAME_WEIGHT = 100

        /** Weight of a native name match. */
        const val NATIVE_NAME_WEIGHT = 60
    }
}
