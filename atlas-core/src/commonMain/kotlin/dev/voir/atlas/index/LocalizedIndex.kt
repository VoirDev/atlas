package dev.voir.atlas.index

import dev.voir.atlas.AtlasInternalApi
import dev.voir.atlas.TranslationLocales

/**
 * Keeps one alphabetical ordering of a record set per translation locale.
 *
 * Records are ordered by the name a reader of that locale actually sees, collated the way that
 * language sorts. Each ordering is built on first use and then reused, so an application only pays
 * for the locales it reads in. Building is thread safe: concurrent first reads share one sort.
 *
 * @param records Every record in the set, in dataset order.
 * @param locales Locales the owning [dev.voir.atlas.Atlas] holds.
 * @param displayName Resolves the name shown for a record in a locale, or in English for null.
 * @param tieBreaker Stable identifier ordering records that share a display name.
 */
@AtlasInternalApi
public class LocalizedIndex<T : Any>(
    private val records: List<T>,
    private val locales: TranslationLocales,
    private val displayName: (T, String?) -> String,
    private val tieBreaker: (T) -> String,
) {
    /** Lazily built ordering per locale id, with null for English. */
    private val orderings: Map<String?, Lazy<List<T>>> =
        (listOf(null) + locales.available).associateWith { locale -> lazy { sort(records, locale) } }

    /**
     * Returns every record ordered by its display name in a locale.
     * @param locale Locale tag as a caller supplied it, or null for English.
     * @return Records in display order.
     */
    public fun sorted(locale: String?): List<T> = orderings.getValue(locales.resolve(locale)).value

    /**
     * Orders a subset the same way [sorted] orders the whole set.
     *
     * A subset that is in fact the whole set is answered from the cached ordering.
     *
     * @param subset Records to order.
     * @param locale Locale tag as a caller supplied it, or null for English.
     * @return The subset in display order.
     */
    public fun sortSubset(subset: List<T>, locale: String?): List<T> {
        if (subset === records) {
            return sorted(locale)
        }

        if (subset.size < 2) {
            return subset
        }

        return sort(subset, locales.resolve(locale))
    }

    /**
     * Sorts records by their display name in a resolved locale.
     * @param values Records to sort.
     * @param locale Locale id from [TranslationLocales.available], or null for English.
     * @return The records in display order.
     */
    private fun sort(values: List<T>, locale: String?): List<T> =
        sortedByCollation(values, locale ?: BASE_LOCALE, { displayName(it, locale) }, tieBreaker)

    private companion object {
        /** Locale English names are collated in. */
        const val BASE_LOCALE = "en"
    }
}
