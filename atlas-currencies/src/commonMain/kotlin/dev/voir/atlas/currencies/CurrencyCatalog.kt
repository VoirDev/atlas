package dev.voir.atlas.currencies

import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every currency an [dev.voir.atlas.Atlas] holds, with lookups, ordering and search.
 *
 * Obsolete currencies are included everywhere and flagged with [Currency.isObsolete].
 *
 * @param records Every currency, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class CurrencyCatalog internal constructor(
    records: List<Currency>,
    locales: TranslationLocales,
) {
    /** Currencies by alphabetic code. */
    private val byCode = IdIndex.of(records) { it.code.value }

    /** Currencies by numeric code. */
    private val byNumericCode = IdIndex.of(records) { it.numericCode }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { currency, locale -> currency.name[locale] }, { it.code.value })

    /**
     * Every currency, most popular first.
     *
     * Currencies of equal popularity are in English alphabetical order.
     */
    public val all: List<Currency> = names.sorted(null).sortedByDescending { it.popularity }

    /**
     * Looks up a currency by its alphabetic or numeric ISO 4217 code.
     * @param code `USD`, `usd` or `840`.
     * @return The currency, or null when no currency has that code.
     */
    public operator fun get(code: String): Currency? = byCode[code] ?: byNumericCode[code]

    /**
     * Looks up a currency by its alphabetic code.
     * @param code Alphabetic code.
     * @return The currency, or null when no currency has that code.
     */
    public operator fun get(code: CurrencyCode): Currency? = byCode[code.value]

    /**
     * Returns every currency in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Currencies collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Currency> = names.sorted(locale)

    /**
     * Finds currencies by name in any locale, code, numeric code, native name or symbol.
     *
     * Matching ignores case and accents and tolerates typos. Exact matches rank above prefixes,
     * prefixes above substrings, and typo matches last; equally relevant currencies are ordered by
     * popularity.
     *
     * @param query Text to search for, such as `dollar`, `eur` or `€`.
     * @param limit Most results to return, or null for every match.
     * @return Matching currencies, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Currency> =
        Ranking.search(all, query, limit, ::score) { -it.popularity }

    /**
     * Scores a currency against a query by its strongest matching field.
     * @param currency Currency to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(currency: Currency, query: SearchQuery): Int = maxOf(
        currency.name.score(query, NAME_WEIGHT),
        query.score(currency.code.value, CODE_WEIGHT),
        query.score(currency.numericCode, NUMERIC_CODE_WEIGHT),
        query.score(currency.nativeName, NATIVE_NAME_WEIGHT),
        query.score(currency.symbol, SYMBOL_WEIGHT),
    )

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100

        /** Weight of an alphabetic code match. */
        const val CODE_WEIGHT = 80

        /** Weight of a numeric code match. */
        const val NUMERIC_CODE_WEIGHT = 70

        /** Weight of a native name match. */
        const val NATIVE_NAME_WEIGHT = 60

        /** Weight of a symbol match. */
        const val SYMBOL_WEIGHT = 40
    }
}
