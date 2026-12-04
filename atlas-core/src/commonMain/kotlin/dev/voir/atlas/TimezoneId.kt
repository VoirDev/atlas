package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * IANA time zone identifier, such as `Europe/Paris`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Zone name as the IANA database spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class TimezoneId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "Time zone id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
