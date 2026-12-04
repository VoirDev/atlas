@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package dev.voir.atlas.index

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSLocale
import platform.Foundation.NSMakeRange
import platform.Foundation.NSString
import platform.Foundation.compare
import platform.Foundation.create
import platform.Foundation.decomposedStringWithCompatibilityMapping

internal actual fun decomposeCompatibility(value: String): String =
    NSString.create(string = value).decomposedStringWithCompatibilityMapping

internal actual fun <T> sortedByCollation(
    values: List<T>,
    locale: String,
    name: (T) -> String,
    tieBreaker: (T) -> String,
): List<T> {
    val collationLocale = NSLocale(localeIdentifier = locale)

    // Bridge each name to NSString once rather than in every comparison.
    return values
        .map { Keyed(NSString.create(string = name(it)), tieBreaker(it), it) }
        .sortedWith { first, second ->
            val byName = first.name.compare(
                string = second.name.toString(),
                options = 0u,
                range = NSMakeRange(0u, first.name.length),
                locale = collationLocale,
            )
            if (byName != 0L) byName.toInt() else first.tieBreaker.compareTo(second.tieBreaker)
        }
        .map { it.record }
}

/**
 * A record decorated with what it sorts by.
 * @property name The record's name, bridged to Foundation.
 * @property tieBreaker Stable identifier for records whose names collate equally.
 * @property record The record itself.
 */
private class Keyed<T>(
    val name: NSString,
    val tieBreaker: String,
    val record: T,
)
