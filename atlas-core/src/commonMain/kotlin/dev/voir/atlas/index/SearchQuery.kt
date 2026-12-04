package dev.voir.atlas.index

import dev.voir.atlas.AtlasInternalApi

/**
 * A folded query, prepared once and reused across every candidate in one search.
 *
 * Scores rank match kinds: an exact match earns a field's full weight, a prefix and a substring
 * earn less, and trigram similarity is consulted only when nothing literal matched, so a typo
 * tolerance hit can never displace a literal one.
 *
 * @property raw Trimmed query exactly as the caller supplied it.
 */
@AtlasInternalApi
public class SearchQuery private constructor(
    public val raw: String,
    /** Folded query used for all comparisons. */
    private val normalized: String,
    /** Trigrams of [normalized], or empty when the query is too short to score fuzzily. */
    private val trigrams: Set<String>,
) {
    /**
     * Scores a raw candidate against this query, folding it first.
     *
     * For short scalar fields, such as ISO codes, calling codes and symbols. Names are folded once
     * when a record is built and scored through its localized name.
     *
     * @param candidate Raw candidate text; null and blank candidates never match.
     * @param weight Score awarded for an exact match on this field. Weaker match kinds scale down.
     * @return Score for the candidate, or 0 when it does not match at all.
     */
    public fun score(candidate: String?, weight: Int): Int = score(FoldedText.of(candidate), weight)

    /**
     * Scores a folded candidate against this query.
     * @param candidate Folded candidate text; empty candidates never match.
     * @param weight Score awarded for an exact match on this field. Weaker match kinds scale down.
     * @return Score for the candidate, or 0 when it does not match at all.
     */
    internal fun score(candidate: FoldedText, weight: Int): Int {
        val value = candidate.value
        if (value.isEmpty()) {
            return 0
        }

        return when {
            value == normalized -> weight
            value.startsWith(normalized) -> weight - PREFIX_PENALTY
            value.contains(normalized) -> weight - SUBSTRING_PENALTY
            else -> fuzzyScore(value, weight)
        }
    }

    /**
     * Tests whether a folded candidate literally contains this query.
     *
     * Used by filters, which narrow a known set rather than rank it. Filters stay literal on purpose:
     * a fuzzy filter would make the size of a filtered list depend on similarity thresholds.
     *
     * @param candidate Folded candidate text; empty candidates never match.
     * @return True when the candidate contains the folded query.
     */
    internal fun matches(candidate: FoldedText): Boolean =
        candidate.value.isNotEmpty() && candidate.value.contains(normalized)

    /**
     * Scores a candidate by trigram similarity, below every literal match of the same field.
     * @param normalizedCandidate Folded candidate text.
     * @param weight Score awarded for an exact match on this field.
     * @return Score for the candidate, or 0 when it is not similar enough.
     */
    private fun fuzzyScore(normalizedCandidate: String, weight: Int): Int {
        if (trigrams.isEmpty()) {
            return 0
        }

        val similarity = TextIndex.similarity(trigrams, normalizedCandidate)
        if (similarity < TextIndex.MIN_TRIGRAM_SIMILARITY) {
            return 0
        }

        val fuzzyWeight = weight - FUZZY_PENALTY
        return if (fuzzyWeight <= 0) 0 else (fuzzyWeight * similarity).toInt().coerceAtLeast(1)
    }

    /** Preparation of caller-supplied queries. */
    public companion object {
        /** Score a prefix match loses against an exact one. */
        private const val PREFIX_PENALTY = 5

        /** Score a substring match loses against an exact one. */
        private const val SUBSTRING_PENALTY = 10

        /** Score every fuzzy match loses before similarity scales it down. */
        private const val FUZZY_PENALTY = 20

        /**
         * Prepares a caller-supplied query for scoring.
         * @param raw Raw query text.
         * @return Prepared query, or null when the query is blank after trimming.
         */
        public fun of(raw: String): SearchQuery? {
            val trimmed = raw.trim()
            val normalized = TextIndex.normalize(trimmed)
            if (normalized.isEmpty()) {
                return null
            }

            val trigrams = if (normalized.length >= TextIndex.MIN_TRIGRAM_QUERY_LENGTH) {
                TextIndex.trigrams(normalized)
            } else {
                emptySet()
            }

            return SearchQuery(raw = trimmed, normalized = normalized, trigrams = trigrams)
        }
    }
}
