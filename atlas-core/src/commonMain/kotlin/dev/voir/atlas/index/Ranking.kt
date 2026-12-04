package dev.voir.atlas.index

import dev.voir.atlas.AtlasInternalApi

/** Orders records by how well they match a search query. */
@AtlasInternalApi
public object Ranking {
    /**
     * Ranks records by relevance, dropping anything that does not match.
     *
     * Each record produces exactly one score, so a record appears at most once and a caller's limit
     * always applies to distinct records.
     *
     * @param records Candidate records.
     * @param query Prepared search query.
     * @param score Relevance of one record against the query; zero or less means no match.
     * @param tieBreaker Stable value, such as popularity or the identifier, ordering equal relevance.
     * @return Matching records, most relevant first.
     */
    public fun <T> rank(
        records: List<T>,
        query: SearchQuery,
        score: (T, SearchQuery) -> Int,
        tieBreaker: (T) -> Comparable<*>,
    ): List<T> {
        val scored = ArrayList<Pair<T, Int>>()
        for (record in records) {
            val relevance = score(record, query)
            if (relevance > 0) {
                scored += record to relevance
            }
        }

        scored.sortWith(compareByDescending<Pair<T, Int>> { it.second }.thenBy { tieBreaker(it.first) })
        return scored.map { it.first }
    }

    /**
     * Runs a catalog's `search`: prepares the caller's query, ranks, and applies the limit.
     *
     * Every catalog's search shares this contract: a blank query finds nothing, and a negative
     * limit is a caller mistake.
     *
     * @param records Candidate records, in the order equally relevant ties should keep.
     * @param query Raw query as the caller supplied it.
     * @param limit Most results to return, or null for every match.
     * @param score Relevance of one record against the query; zero or less means no match.
     * @param tieBreaker Stable value ordering records of equal relevance.
     * @return Matching records, most relevant first.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun <T> search(
        records: List<T>,
        query: String,
        limit: Int?,
        score: (T, SearchQuery) -> Int,
        tieBreaker: (T) -> Comparable<*>,
    ): List<T> {
        require(limit == null || limit >= 0) { "limit must not be negative: $limit" }
        val prepared = SearchQuery.of(query) ?: return emptyList()

        val ranked = rank(records, prepared, score, tieBreaker)
        return if (limit == null) ranked else ranked.take(limit)
    }
}
