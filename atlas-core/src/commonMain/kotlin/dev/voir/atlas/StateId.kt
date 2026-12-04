package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * Identifier of a state or other first-level subdivision, such as `US-DE`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Subdivision identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class StateId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "State id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
