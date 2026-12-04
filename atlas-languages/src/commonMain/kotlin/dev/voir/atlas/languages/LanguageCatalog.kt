package dev.voir.atlas.languages

import dev.voir.atlas.LanguageCode
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every language an [dev.voir.atlas.Atlas] holds, with lookups, ordering and search.
 *
 * @param records Every language, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class LanguageCatalog internal constructor(
    records: List<Language>,
    locales: TranslationLocales,
) {
    /** Languages by code. */
    private val byCode = IdIndex.of(records) { it.code.value }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { language, locale -> language.name[locale] }, { it.code.value })

    /** Every language in English alphabetical order. */
    public val all: List<Language> get() = names.sorted(null)

    /**
     * Looks up a language by its ISO 639-1 code.
     * @param code Code in any case, such as `de`.
     * @return The language, or null when no language has that code.
     */
    public operator fun get(code: String): Language? = byCode[code]

    /**
     * Looks up a language by its ISO 639-1 code.
     * @param code Language code.
     * @return The language, or null when no language has that code.
     */
    public operator fun get(code: LanguageCode): Language? = byCode[code.value]

    /**
     * Returns every language in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Languages collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Language> = names.sorted(locale)

    /**
     * Finds languages by name in any locale, code or native name.
     *
     * Matching ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `german`, `de` or `deutsch`.
     * @param limit Most results to return, or null for every match.
     * @return Matching languages, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Language> =
        Ranking.search(all, query, limit, ::score) { it.code.value }

    /**
     * Scores a language against a query by its strongest matching field.
     * @param language Language to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(language: Language, query: SearchQuery): Int = maxOf(
        language.name.score(query, NAME_WEIGHT),
        query.score(language.code.value, CODE_WEIGHT),
        query.score(language.nativeName, NATIVE_NAME_WEIGHT),
    )

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100

        /** Weight of a code match. */
        const val CODE_WEIGHT = 80

        /** Weight of a native name match. */
        const val NATIVE_NAME_WEIGHT = 60
    }
}
