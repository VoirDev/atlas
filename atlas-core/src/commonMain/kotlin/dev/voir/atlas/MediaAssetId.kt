package dev.voir.atlas

import kotlin.jvm.JvmInline

/**
 * Identifier of a bundled image, such as `crypto-btc-square`.
 *
 * Lives in `atlas-core` so that records of other datasets can reference it without depending on
 * its data.
 *
 * @property value Asset identifier as the data spells it.
 * @throws IllegalArgumentException When [value] is blank.
 */
@JvmInline
public value class MediaAssetId(public val value: String) {
    init {
        require(value.isNotBlank()) {
            "Media asset id must not be blank: '$value'"
        }
    }

    /** @return The identifier itself. */
    override fun toString(): String = value
}
