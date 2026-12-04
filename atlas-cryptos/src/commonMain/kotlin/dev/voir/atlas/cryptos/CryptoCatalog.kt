package dev.voir.atlas.cryptos

import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every cryptocurrency an [dev.voir.atlas.Atlas] holds, with lookups and search.
 *
 * @param records Every cryptocurrency, in data order.
 * @param locales Translation locales the Atlas holds; names are not translated.
 */
public class CryptoCatalog internal constructor(
    records: List<Crypto>,
    locales: TranslationLocales,
) {
    /** Cryptocurrencies by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Cryptocurrencies by ticker symbol. */
    private val byCode = IdIndex.of(records) { it.code }

    /**
     * Every cryptocurrency, most popular first.
     *
     * Cryptocurrencies of equal popularity are in alphabetical order.
     */
    public val all: List<Crypto> =
        LocalizedIndex(records, locales, { crypto, _ -> crypto.name }, { it.id.value }).sorted(null)
            .sortedByDescending { it.popularity }

    /**
     * Looks up a cryptocurrency by identifier or ticker symbol.
     * @param idOrCode Identifier or ticker in any case, such as `btc` or `BTC`.
     * @return The cryptocurrency, or null when none matches.
     */
    public operator fun get(idOrCode: String): Crypto? = byId[idOrCode] ?: byCode[idOrCode]

    /**
     * Looks up a cryptocurrency by identifier.
     * @param id Cryptocurrency identifier.
     * @return The cryptocurrency, or null when none has that identifier.
     */
    public operator fun get(id: CryptoId): Crypto? = byId[id.value]

    /**
     * Finds cryptocurrencies by name, ticker symbol or identifier.
     *
     * Matching ignores case and accents and tolerates typos; equally relevant results are ordered by
     * popularity.
     *
     * @param query Text to search for, such as `bitcoin` or `eth`.
     * @param limit Most results to return, or null for every match.
     * @return Matching cryptocurrencies, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Crypto> =
        Ranking.search(all, query, limit, ::score) { -it.popularity }

    /**
     * Scores a cryptocurrency against a query by its strongest matching field.
     * @param crypto Cryptocurrency to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(crypto: Crypto, query: SearchQuery): Int = maxOf(
        query.score(crypto.name, NAME_WEIGHT),
        query.score(crypto.code, CODE_WEIGHT),
        query.score(crypto.id.value, ID_WEIGHT),
    )

    private companion object {
        /** Weight of a name match. */
        const val NAME_WEIGHT = 100

        /** Weight of a ticker symbol match. */
        const val CODE_WEIGHT = 95

        /** Weight of an identifier match. */
        const val ID_WEIGHT = 90
    }
}
