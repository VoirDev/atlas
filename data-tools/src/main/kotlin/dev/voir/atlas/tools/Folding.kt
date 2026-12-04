package dev.voir.atlas.tools

import java.text.Normalizer

/**
 * Folds text the way `TextIndex.normalize` in `atlas-core` does, to judge names as search will.
 *
 * `atlas-core` generates its own sources with this tool, so the tool cannot link it; this copy must
 * change together with `TextIndex.normalize`.
 */
object Folding {
    /** Dots and apostrophes, which sit inside a word. */
    private const val WORD_INTERNAL_PUNCTUATION = ".'‘’ʼ`"

    /** Unicode categories that separate words, along with whitespace. */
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
     * Folds text for comparison.
     * @param value Raw text.
     * @return Folded text.
     */
    fun fold(value: String): String {
        val folded = Normalizer.normalize(value, Normalizer.Form.NFKD)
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
}
