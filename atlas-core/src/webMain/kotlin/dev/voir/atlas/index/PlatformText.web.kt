package dev.voir.atlas.index

internal actual fun decomposeCompatibility(value: String): String = normalizeNfkd(value)

internal actual fun <T> sortedByCollation(
    values: List<T>,
    locale: String,
    name: (T) -> String,
    tieBreaker: (T) -> String,
): List<T> {
    val collator = Intl.Collator(locale)
    return values
        .map { Keyed(name(it), tieBreaker(it), it) }
        .sortedWith { first, second ->
            val byName = collator.compare(first.name, second.name)
            if (byName != 0) byName else first.tieBreaker.compareTo(second.tieBreaker)
        }
        .map { it.record }
}

/**
 * Applies `String.prototype.normalize("NFKD")`.
 * @param value Text to decompose.
 * @return The decomposed text.
 */
@OptIn(ExperimentalWasmJsInterop::class)
private fun normalizeNfkd(value: String): String = js("value.normalize('NFKD')")

/** The ECMAScript internationalization namespace. */
private external object Intl {
    /**
     * Language-sensitive string comparison.
     * @param locales Locale tag the compared strings are written in.
     */
    class Collator(locales: String) {
        /**
         * Compares two strings in collation order.
         * @param x First string.
         * @param y Second string.
         * @return Negative, zero or positive as [x] sorts before, with or after [y].
         */
        fun compare(x: String, y: String): Int
    }
}

/**
 * A record decorated with what it sorts by.
 * @property name The record's name.
 * @property tieBreaker Stable identifier for records whose names collate equally.
 * @property record The record itself.
 */
private class Keyed<T>(
    val name: String,
    val tieBreaker: String,
    val record: T,
)
