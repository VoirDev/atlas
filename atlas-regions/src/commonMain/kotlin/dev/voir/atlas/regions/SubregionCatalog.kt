package dev.voir.atlas.regions

import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking

/**
 * Every subregion an [dev.voir.atlas.Atlas] holds, with lookups, ordering and search.
 *
 * @param records Every subregion, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class SubregionCatalog internal constructor(
    records: List<Subregion>,
    locales: TranslationLocales,
) {
    /** Subregions by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { subregion, locale -> subregion.name[locale] }, { it.id.value })

    /** Subregions by region, each group in English alphabetical order. */
    private val byRegionId by lazy { IdIndex.grouped(all) { it.regionId.value } }

    /** Every subregion in English alphabetical order. */
    public val all: List<Subregion> get() = names.sorted(null)

    /**
     * Looks up a subregion by identifier.
     * @param id Identifier in any case, such as `western-europe`.
     * @return The subregion, or null when no subregion has that identifier.
     */
    public operator fun get(id: String): Subregion? = byId[id]

    /**
     * Looks up a subregion by identifier.
     * @param id Subregion identifier.
     * @return The subregion, or null when no subregion has that identifier.
     */
    public operator fun get(id: SubregionId): Subregion? = byId[id.value]

    /**
     * Returns the subregions of a region.
     * @param regionId Region identifier in any case, such as `europe`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The region's subregions; empty for an unknown region.
     */
    public fun byRegion(regionId: String, locale: String? = null): List<Subregion> =
        inOrder(byRegionId[regionId].orEmpty(), locale)

    /**
     * Returns the subregions of a region.
     * @param regionId Region identifier.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The region's subregions; empty for an unknown region.
     */
    public fun byRegion(regionId: RegionId, locale: String? = null): List<Subregion> = byRegion(regionId.value, locale)

    /**
     * Returns every subregion in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Subregions collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Subregion> = names.sorted(locale)

    /**
     * Finds subregions by name in any locale, ignoring case and accents and tolerating typos.
     * @param query Text to search for, such as `western`.
     * @param limit Most results to return, or null for every match.
     * @return Matching subregions, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Subregion> =
        Ranking.search(all, query, limit, { subregion, prepared -> subregion.name.score(prepared, NAME_WEIGHT) }) {
            it.id.value
        }

    /**
     * Orders a group, already in English order, for a locale.
     * @param group Subregions in English alphabetical order.
     * @param locale Locale tag, or null for English.
     * @return The group in that locale's alphabetical order.
     */
    private fun inOrder(group: List<Subregion>, locale: String?): List<Subregion> =
        if (locale == null) group else names.sortSubset(group, locale)

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100
    }
}
