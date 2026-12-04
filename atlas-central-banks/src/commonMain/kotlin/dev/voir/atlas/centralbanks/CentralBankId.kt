package dev.voir.atlas.centralbanks

import kotlin.jvm.JvmInline

/**
 * Identifier of a central bank, such as `european-central-bank`.
 *
 * @property value Identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class CentralBankId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "Central bank id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
