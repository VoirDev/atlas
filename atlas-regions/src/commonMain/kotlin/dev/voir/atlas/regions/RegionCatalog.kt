package dev.voir.atlas.regions

import dev.voir.atlas.RegionId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking

/**
 * Every region an [dev.voir.atlas.Atlas] holds, with lookups, ordering and search.
 *
 * @param records Every region, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class RegionCatalog internal constructor(
    records: List<Region>,
    locales: TranslationLocales,
) {
    /** Regions by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { region, locale -> region.name[locale] }, { it.id.value })

    /** Every region in English alphabetical order. */
    public val all: List<Region> get() = names.sorted(null)

    /**
     * Looks up a region by identifier.
     * @param id Identifier in any case, such as `europe`.
     * @return The region, or null when no region has that identifier.
     */
    public operator fun get(id: String): Region? = byId[id]

    /**
     * Looks up a region by identifier.
     * @param id Region identifier.
     * @return The region, or null when no region has that identifier.
     */
    public operator fun get(id: RegionId): Region? = byId[id.value]

    /**
     * Returns every region in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Regions collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Region> = names.sorted(locale)

    /**
     * Finds regions by name in any locale, ignoring case and accents and tolerating typos.
     * @param query Text to search for, such as `europa`.
     * @param limit Most results to return, or null for every match.
     * @return Matching regions, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Region> =
        Ranking.search(all, query, limit, { region, prepared -> region.name.score(prepared, NAME_WEIGHT) }) { it.id.value }

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100
    }
}
