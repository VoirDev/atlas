package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * Identifier of a flag image, such as `us` or `gb-sct`.
 *
 * Lives in `atlas-core` so that records of any dataset can reference flags.
 *
 * @property value Flag identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class FlagId(public val value: String) {
    init {
        require(value.isNotBlank()) { "Flag id must not be blank" }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
