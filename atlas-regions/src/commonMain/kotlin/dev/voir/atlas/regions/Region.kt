package dev.voir.atlas.regions

import dev.voir.atlas.LocalizedName
import dev.voir.atlas.RegionId

/**
 * A continental region, such as Europe.
 *
 * One instance exists per region in an [dev.voir.atlas.Atlas]; compare regions by [id].
 *
 * @property id Region identifier, such as `europe`.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property wikiDataId Wikidata item describing the region, such as `Q46`.
 */
public class Region internal constructor(
    public val id: RegionId,
    public val name: LocalizedName,
    public val wikiDataId: String,
) {
    /** @return `Region(europe)`. */
    override fun toString(): String = "Region($id)"
}
