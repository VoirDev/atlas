package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * Identifier of a world subregion, such as `western-europe`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Subregion identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class SubregionId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "Subregion id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
