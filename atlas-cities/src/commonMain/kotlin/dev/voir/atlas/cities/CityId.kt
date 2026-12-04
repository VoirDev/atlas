package dev.voir.atlas.cities

import kotlin.jvm.JvmInline

/**
 * Identifier of a city, such as `111974`.
 *
 * @property value Positive numeric identifier.
 * @throws IllegalArgumentException When [value] is not positive.
 */
@JvmInline
public value class CityId(public val value: Int) {
    init {
        require(value > 0) {
            "City id must be positive: $value"
        }
    }

    /** @return The identifier as decimal digits. */
    override fun toString(): String = value.toString()
}
