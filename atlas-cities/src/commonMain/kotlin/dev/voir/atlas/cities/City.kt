package dev.voir.atlas.cities

import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.LocalizedName
import dev.voir.atlas.StateId

/**
 * A city, town or other populated place.
 *
 * One instance exists per city in an [dev.voir.atlas.Atlas]; compare cities by [id].
 *
 * @property id Numeric city identifier.
 * @property countryCode Country the city lies in.
 * @property stateId State the city lies in.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property coordinates Location of the city.
 */
public class City internal constructor(
    public val id: CityId,
    public val countryCode: CountryCode,
    public val stateId: StateId,
    public val name: LocalizedName,
    public val coordinates: Coordinates,
) {
    /** @return `City(111974)`. */
    override fun toString(): String = "City($id)"
}
