package dev.voir.atlas.states

import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.LocalizedName
import dev.voir.atlas.StateId

/**
 * A first-level subdivision of a country, such as a state, province or region.
 *
 * One instance exists per state in an [dev.voir.atlas.Atlas]; compare states by [id].
 *
 * @property id Subdivision identifier, prefixed with its country code, such as `US-DE`.
 * @property countryCode Country the state belongs to.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property code Code of the subdivision within its country, such as `DE`, or null when it has none.
 * @property type Kind of subdivision as the data names it, such as `state` or `province`, or null
 *   when unknown.
 * @property coordinates Approximate centre of the state, or null when unknown.
 */
public class State internal constructor(
    public val id: StateId,
    public val countryCode: CountryCode,
    public val name: LocalizedName,
    public val code: String?,
    public val type: String?,
    public val coordinates: Coordinates?,
) {
    /** @return `State(US-DE)`. */
    override fun toString(): String = "State($id)"
}
