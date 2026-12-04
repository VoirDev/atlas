package dev.voir.atlas.timezones

import dev.voir.atlas.TimezoneId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every time zone an [dev.voir.atlas.Atlas] holds, with lookups, ordering and search.
 *
 * @param records Every time zone, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class TimezoneCatalog internal constructor(
    records: List<Timezone>,
    locales: TranslationLocales,
) {
    /** Time zones by IANA name. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { timezone, locale -> timezone.name[locale] }, { it.id.value })

    /** Every time zone from the westernmost offset to the easternmost, then by IANA name. */
    public val all: List<Timezone> = records.sortedWith(compareBy<Timezone> { it.utcOffset }.thenBy { it.id.value })

    /**
     * Looks up a time zone by its IANA name.
     * @param id Name in any case, such as `Europe/Paris`.
     * @return The time zone, or null when no time zone has that name.
     */
    public operator fun get(id: String): Timezone? = byId[id]

    /**
     * Looks up a time zone by its IANA name.
     * @param id Time zone identifier.
     * @return The time zone, or null when no time zone has that name.
     */
    public operator fun get(id: TimezoneId): Timezone? = byId[id.value]

    /**
     * Returns every time zone in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Time zones collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Timezone> = names.sorted(locale)

    /**
     * Finds time zones by name in any locale, IANA name or abbreviation.
     *
     * Matching ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `central european`, `paris` or `cet`.
     * @param limit Most results to return, or null for every match.
     * @return Matching time zones, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Timezone> =
        Ranking.search(all, query, limit, ::score) { it.id.value }

    /**
     * Scores a time zone against a query by its strongest matching field.
     * @param timezone Time zone to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(timezone: Timezone, query: SearchQuery): Int = maxOf(
        timezone.name.score(query, NAME_WEIGHT),
        query.score(timezone.id.value, ID_WEIGHT),
        query.score(timezone.abbreviation, ABBREVIATION_WEIGHT),
    )

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100

        /** Weight of an IANA name match. */
        const val ID_WEIGHT = 90

        /** Weight of an abbreviation match. */
        const val ABBREVIATION_WEIGHT = 70
    }
}
