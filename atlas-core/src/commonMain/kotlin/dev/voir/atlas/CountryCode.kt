package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * ISO 3166-1 alpha-2 country code, such as `US`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Two uppercase Latin letters.
 * @throws IllegalArgumentException When [value] is not two uppercase Latin letters.
 */
@JvmInline
public value class CountryCode(public val value: String) {
    init {
        require(value.length == 2 && value.all { it in 'A'..'Z' }) {
            "Country code must be two uppercase Latin letters: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
