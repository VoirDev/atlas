package dev.voir.atlas.media.wire

import kotlinx.serialization.Serializable

/**
 * Every flag, as `atlas-media` encodes them.
 * @property flags Flags in `data/flags.json` order.
 */
@Serializable
internal class FlagsWire(
    val flags: List<FlagWire> = emptyList(),
)

/**
 * One record of `data/flags.json`.
 * @property id Flag identifier, such as `us`.
 * @property caption English caption, such as `United States`.
 * @property emoji Flag emoji.
 * @property square Image of the flag at 1:1, when there is one.
 * @property wide Image of the flag at 4:3, when there is one.
 */
@Serializable
internal class FlagWire(
    val id: String,
    val caption: String,
    val emoji: String,
    val square: String? = null,
    val wide: String? = null,
)
