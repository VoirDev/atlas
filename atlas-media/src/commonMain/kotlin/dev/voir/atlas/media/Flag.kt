package dev.voir.atlas.media

import dev.voir.atlas.FlagId

/**
 * A flag of a country, territory, region or organisation.
 *
 * Captions are not translated. One instance exists per flag in an [dev.voir.atlas.Atlas]; compare
 * flags by [id].
 *
 * @property id Flag identifier, such as `us`.
 * @property caption English caption, such as `United States`.
 * @property emoji Flag emoji, such as `🇺🇸`.
 * @property square Image of the flag at 1:1, or null when there is none.
 * @property wide Image of the flag at 4:3, or null when there is none.
 */
public class Flag internal constructor(
    public val id: FlagId,
    public val caption: String,
    public val emoji: String,
    public val square: MediaAsset?,
    public val wide: MediaAsset?,
) {
    /** @return `Flag(us)`. */
    override fun toString(): String = "Flag($id)"
}
