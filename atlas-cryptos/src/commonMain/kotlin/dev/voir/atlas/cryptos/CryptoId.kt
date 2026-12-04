package dev.voir.atlas.cryptos

import kotlin.jvm.JvmInline

/**
 * Identifier of a cryptocurrency, such as `btc`.
 *
 * @property value Identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class CryptoId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "Crypto id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
