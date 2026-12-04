package dev.voir.atlas.regions

import dev.voir.atlas.LocalizedName
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId

/**
 * A part of a continental region, such as Western Europe.
 *
 * One instance exists per subregion in an [dev.voir.atlas.Atlas]; compare subregions by [id].
 *
 * @property id Subregion identifier, such as `western-europe`.
 * @property regionId Region the subregion belongs to.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property wikiDataId Wikidata item describing the subregion.
 */
public class Subregion internal constructor(
    public val id: SubregionId,
    public val regionId: RegionId,
    public val name: LocalizedName,
    public val wikiDataId: String,
) {
    /** @return `Subregion(western-europe)`. */
    override fun toString(): String = "Subregion($id)"
}
