package dev.voir.atlas.index

import java.text.CollationKey
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

internal actual fun decomposeCompatibility(value: String): String =
    Normalizer.normalize(value, Normalizer.Form.NFKD)

internal actual fun <T> sortedByCollation(
    values: List<T>,
    locale: String,
    name: (T) -> String,
    tieBreaker: (T) -> String,
): List<T> {
    // A collator is not thread safe, so each sort creates its own.
    val collator = Collator.getInstance(Locale.forLanguageTag(locale))

    // Collation keys let the collator analyse each name once rather than in every comparison.
    return values
        .map { Keyed(collator.getCollationKey(name(it)), tieBreaker(it), it) }
        .sortedWith(compareBy<Keyed<T>>({ it.key }, { it.tieBreaker }))
        .map { it.record }
}

/**
 * A record decorated with what it sorts by.
 * @property key Collation key of the record's name.
 * @property tieBreaker Stable identifier for records whose names collate equally.
 * @property record The record itself.
 */
private class Keyed<T>(
    val key: CollationKey,
    val tieBreaker: String,
    val record: T,
)
