package dev.voir.atlas

import dev.voir.atlas.index.FoldedText
import dev.voir.atlas.index.SearchQuery

/**
 * A record's name in English and in every translation locale [Atlas] holds.
 *
 * Reading a name never fails: a locale without a translation falls back to another locale of the
 * same language, and then to the English [base] name.
 *
 * A record may also carry aliases, the other names people use for it, such as "USA" or "Czech
 * Republic". They are grouped by locale like the names, but search considers every one of them
 * whatever locale the caller reads.
 *
 * Every distinct name and alias is folded for search when the record is built, so a search folds
 * only its query and then compares.
 *
 * @property base Base English name, always present.
 */
public class LocalizedName private constructor(
    public val base: String,
    /** Translated names keyed by canonical locale id, in [TranslationLocales.SUPPORTED] order. */
    private val translations: Map<String, String>,
    /** English aliases. */
    private val baseAliases: List<String>,
    /** Aliases keyed by canonical locale id; a locale without aliases has no entry. */
    private val translatedAliases: Map<String, List<String>>,
    /** Every distinct name this record is known by, folded for comparison. */
    private val searchNames: List<FoldedText>,
    /** Every distinct alias not already among [searchNames], folded for comparison. */
    private val searchAliases: List<FoldedText>,
) {
    /**
     * Returns the name a reader of a locale should see.
     *
     * The tag matches a translation regardless of case. A tag without an exact translation falls
     * back to its language: `de-AT` reads `de`, `pt-PT` reads `pt` before `pt-BR`, and `zh-TW` reads
     * `zh-CN`. Anything else, English included, reads [base].
     *
     * @param locale Locale tag as a caller supplied it, or null for English.
     * @return The translated name, or [base] when there is none.
     */
    public operator fun get(locale: String?): String = translationLocale(locale)?.let(translations::getValue) ?: base

    /**
     * Returns the aliases a reader of a locale should see, in the same locale as [get].
     *
     * Aliases follow the name rather than falling back on their own: when the name falls back to
     * English, so do the aliases, and a translated name without aliases has none.
     *
     * @param locale Locale tag as a caller supplied it, or null for English.
     * @return Aliases in the locale of the name, possibly empty.
     */
    public fun aliases(locale: String?): List<String> {
        val translated = translationLocale(locale) ?: return baseAliases
        return translatedAliases[translated].orEmpty()
    }

    /**
     * Scores this record's best-matching name against a search query.
     * @param query Prepared search query.
     * @param weight Score awarded for an exact name match.
     * @return Highest score any of the record's names earns.
     */
    @AtlasInternalApi
    public fun score(query: SearchQuery, weight: Int): Int = searchNames.maxOf { query.score(it, weight) }

    /**
     * Scores this record's best-matching alias against a search query.
     * @param query Prepared search query.
     * @param weight Score awarded for an exact alias match.
     * @return Highest score any of the record's aliases earns, or 0 when it has none.
     */
    @AtlasInternalApi
    public fun scoreAliases(query: SearchQuery, weight: Int): Int =
        searchAliases.maxOfOrNull { query.score(it, weight) } ?: 0

    /**
     * Tests this record against a literal name filter, in any language it is known by.
     * @param query Prepared search query.
     * @return True when any of the record's names or aliases contains the query.
     */
    @AtlasInternalApi
    public fun matches(query: SearchQuery): Boolean =
        searchNames.any(query::matches) || searchAliases.any(query::matches)

    /**
     * Finds the translation a locale tag reads.
     * @param locale Locale tag as a caller supplied it, or null for English.
     * @return Key into [translations], or null when the tag reads the base name.
     */
    private fun translationLocale(locale: String?): String? {
        if (locale == null || translations.isEmpty()) {
            return null
        }

        translations.keys.firstOrNull { it.equals(locale, ignoreCase = true) }?.let { return it }

        val language = locale.substringBefore('-')
        val sameLanguage = translations.keys.filter { it.substringBefore('-').equals(language, ignoreCase = true) }
        return sameLanguage.firstOrNull { it.equals(language, ignoreCase = true) } ?: sameLanguage.firstOrNull()
    }

    internal companion object {
        /**
         * Builds localized names from a record's translations.
         * @param base Base English name.
         * @param translations Locale id to translated name pairs; later duplicates are ignored.
         * @param baseAliases English aliases.
         * @param translatedAliases Locale id to alias list pairs; later duplicates are ignored.
         * @return Localized names for the record.
         */
        fun of(
            base: String,
            translations: List<Pair<String, String>>,
            baseAliases: List<String>,
            translatedAliases: List<Pair<String, List<String>>>,
        ): LocalizedName {
            if (translations.isEmpty() && baseAliases.isEmpty() && translatedAliases.isEmpty()) {
                return LocalizedName(
                    base = base,
                    translations = emptyMap(),
                    baseAliases = emptyList(),
                    translatedAliases = emptyMap(),
                    searchNames = listOf(FoldedText.of(base)),
                    searchAliases = emptyList(),
                )
            }

            val byLocale = LinkedHashMap<String, String>(translations.size)
            for ((locale, name) in translations) {
                if (locale !in byLocale) {
                    byLocale[locale] = name
                }
            }

            // Distinct on the folded form: two translations that differ only by case or accent fold
            // to the same text and would otherwise be compared twice for every query.
            val searchNames = (listOf(base) + byLocale.values).mapTo(LinkedHashSet()) { FoldedText.of(it) }

            val aliasesByLocale = HashMap<String, List<String>>(translatedAliases.size)
            for ((locale, aliases) in translatedAliases) {
                if (aliases.isNotEmpty() && locale !in aliasesByLocale) {
                    aliasesByLocale[locale] = aliases
                }
            }

            // An alias that folds to one of the names already scores as a name, the stronger match.
            val searchAliases = (baseAliases + aliasesByLocale.values.flatten())
                .mapTo(LinkedHashSet()) { FoldedText.of(it) }
                .filterNot { it.isEmpty || it in searchNames }

            return LocalizedName(
                base = base,
                translations = byLocale,
                baseAliases = baseAliases,
                translatedAliases = aliasesByLocale,
                searchNames = searchNames.toList(),
                searchAliases = searchAliases,
            )
        }
    }
}
