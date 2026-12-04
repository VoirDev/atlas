package dev.voir.atlas.index

/**
 * Text normalization and similarity scoring shared by every searchable dataset.
 *
 * Both sides of a comparison are folded the same way, which is what makes accented, full-width and
 * Cyrillic queries match: the comparison never depends on the script or the case the caller happened
 * to type. Dataset names are folded once when a catalog is built and a query once per search.
 */
internal object TextIndex {
    /** Shortest query that is scored by trigram similarity; below this, prefixes carry the signal. */
    const val MIN_TRIGRAM_QUERY_LENGTH: Int = 4

    /** Similarity below this is treated as noise rather than a weak match. */
    const val MIN_TRIGRAM_SIMILARITY: Double = 0.3

    /** Dots and apostrophes, which sit inside a word: "U.S.A.", "d'Ivoire", "Мʼянма". */
    private const val WORD_INTERNAL_PUNCTUATION = ".'‘’ʼ`"

    /** Unicode categories that separate words, along with whitespace: "Guinea-Bissau". */
    private val WORD_SEPARATORS = setOf(
        CharCategory.CONNECTOR_PUNCTUATION,
        CharCategory.DASH_PUNCTUATION,
        CharCategory.START_PUNCTUATION,
        CharCategory.END_PUNCTUATION,
        CharCategory.INITIAL_QUOTE_PUNCTUATION,
        CharCategory.FINAL_QUOTE_PUNCTUATION,
        CharCategory.OTHER_PUNCTUATION,
    )

    /**
     * Folds text into the form used for every comparison.
     *
     * Compatibility decomposition splits accented characters into a base letter plus a combining
     * mark, the marks are dropped, and the result is lowercased. Punctuation is then reduced to word
     * boundaries, so the ways people write the same name compare equal: dots and apostrophes vanish,
     * any other punctuation becomes a single space, and a run of single letters closes up. "U.S.A.",
     * "U. S. A." and "USA" all fold to `usa`, and "Guinea-Bissau" to `guinea bissau`.
     *
     * Text that is nothing but punctuation keeps it, so that a query such as `-` still means what
     * it says rather than folding away into no query at all.
     *
     * @param value Raw text from the dataset or from a caller.
     * @return Folded text safe to compare against other folded text.
     */
    fun normalize(value: String): String {
        val folded = decomposeCompatibility(value)
            .filterNot { it.category == CharCategory.NON_SPACING_MARK }
            .lowercase()
            .trim()

        val words = buildString(folded.length) {
            var pendingSeparator = false
            for (char in folded) {
                when {
                    char in WORD_INTERNAL_PUNCTUATION -> Unit
                    char.isWhitespace() || char.category in WORD_SEPARATORS -> pendingSeparator = true
                    else -> {
                        if (pendingSeparator && isNotEmpty()) {
                            append(' ')
                        }
                        pendingSeparator = false
                        append(char)
                    }
                }
            }
        }

        if (words.isEmpty()) {
            return folded
        }

        return closeUpInitials(words)
    }

    /**
     * Joins consecutive single-letter words, which is how initials were spelled out: `u s a`.
     * @param words Words separated by single spaces.
     * @return The words with runs of initials closed up.
     */
    private fun closeUpInitials(words: String): String {
        if (' ' !in words) {
            return words
        }

        val result = StringBuilder(words.length)
        var previousWasInitial = false
        for (word in words.split(' ')) {
            val initial = word.length == 1 && word[0].isLetter()
            if (result.isNotEmpty() && !(initial && previousWasInitial)) {
                result.append(' ')
            }
            result.append(word)
            previousWasInitial = initial
        }

        return result.toString()
    }

    /**
     * Splits folded text into the trigrams used for similarity scoring.
     *
     * The value is padded so that the first and last characters carry the same weight as the middle
     * ones, which is what makes a wrong first letter cost less than a wrong middle.
     *
     * @param normalized Already-folded text.
     * @return Distinct trigrams for the value, or an empty set when it is empty.
     */
    fun trigrams(normalized: String): Set<String> {
        if (normalized.isEmpty()) {
            return emptySet()
        }

        val padded = "  $normalized "
        return (0..padded.length - 3).mapTo(HashSet()) { padded.substring(it, it + 3) }
    }

    /**
     * Scores how similar two already-folded strings are.
     *
     * This is the Jaccard index over their trigram sets: shared trigrams divided by total distinct
     * trigrams. Identical strings score 1.0 and strings with nothing in common score 0.0.
     *
     * @param queryTrigrams Trigrams of the query, computed once per search.
     * @param candidate Folded candidate text.
     * @return Similarity in 0.0..1.0.
     */
    fun similarity(queryTrigrams: Set<String>, candidate: String): Double {
        if (queryTrigrams.isEmpty()) {
            return 0.0
        }

        val candidateTrigrams = trigrams(candidate)
        if (candidateTrigrams.isEmpty()) {
            return 0.0
        }

        val shared = queryTrigrams.count { it in candidateTrigrams }
        if (shared == 0) {
            return 0.0
        }

        val distinct = queryTrigrams.size + candidateTrigrams.size - shared
        return shared.toDouble() / distinct.toDouble()
    }
}
