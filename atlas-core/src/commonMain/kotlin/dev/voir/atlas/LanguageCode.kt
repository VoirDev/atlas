package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * ISO 639-1 language code, such as `en`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Two lowercase Latin letters.
 * @throws IllegalArgumentException When [value] is not two lowercase Latin letters.
 */
@JvmInline
public value class LanguageCode(public val value: String) {
    init {
        require(value.length == 2 && value.all { it in 'a'..'z' }) {
            "Language code must be two lowercase Latin letters: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
