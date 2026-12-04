package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * ISO 4217 alphabetic currency code, such as `USD`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference currencies without
 * depending on the currency data.
 *
 * @property value Three uppercase Latin letters.
 * @throws IllegalArgumentException When [value] is not three uppercase Latin letters.
 */
@JvmInline
public value class CurrencyCode(public val value: String) {
    init {
        require(value.length == 3 && value.all { it in 'A'..'Z' }) {
            "Currency code must be three uppercase Latin letters: '$value'"
        }
    }

    /** @return The code itself, such as `USD`. */
    override fun toString(): String = value
}
