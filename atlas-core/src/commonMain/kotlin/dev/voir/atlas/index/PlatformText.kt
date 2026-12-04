package dev.voir.atlas.index

/**
 * Applies Unicode compatibility decomposition (NFKD) to text.
 *
 * Accented letters split into a base letter and combining marks, and compatibility forms such as
 * full-width letters become their plain equivalents.
 *
 * @param value Text to decompose.
 * @return The decomposed text.
 */
internal expect fun decomposeCompatibility(value: String): String

/**
 * Sorts records alphabetically the way readers of a locale expect, using the platform's collator.
 * @param values Records to sort.
 * @param locale Locale tag the names are written in.
 * @param name Reads the name a record is sorted by.
 * @param tieBreaker Stable identifier ordering records whose names collate equally.
 * @return The records in collation order.
 */
internal expect fun <T> sortedByCollation(
    values: List<T>,
    locale: String,
    name: (T) -> String,
    tieBreaker: (T) -> String,
): List<T>
