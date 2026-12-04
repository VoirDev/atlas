package dev.voir.atlas

/**
 * Translation locales an [Atlas] holds, and resolution of the locale tags callers supply.
 *
 * English is the base language and resolves to null, which reads base names. A tag that names no
 * locale exactly falls back to its language: `de-AT` resolves to `de`, and `zh-TW` to `zh-CN`. When
 * a language has several locales, the one spelled as the bare language wins, so `pt-PT` resolves to
 * `pt` rather than `pt-BR`; failing that, the first one [SUPPORTED] lists.
 *
 * @property all The locales this instance holds translations for, in [SUPPORTED] order.
 */
public class TranslationLocales internal constructor(
    public val all: List<TranslationLocale>,
) {
    /** Ids of [all], in the same order. */
    public val available: List<String> = all.map { it.id }

    /** Locale ids keyed by their lowercased tag. */
    private val byTag: Map<String, String> = available.associateBy { it.lowercase() }

    /** The locale each language falls back to, keyed by its lowercased language. */
    private val byLanguage: Map<String, String> = available
        .groupBy { it.substringBefore('-').lowercase() }
        .mapValues { (language, forms) -> forms.firstOrNull { it.lowercase() == language } ?: forms.first() }

    /**
     * Resolves one locale tag, such as a user's language setting.
     * @param tag Locale tag in any case, such as `pt-br` or `de-AT`, or null.
     * @return Locale id from [available], or null to read base English names.
     */
    public fun resolve(tag: String?): String? {
        val normalized = tag?.trim()?.lowercase()?.ifEmpty { null } ?: return null
        return byTag[normalized] ?: byLanguage[normalized.substringBefore('-')]
    }

    /**
     * Resolves an HTTP `Accept-Language` header.
     *
     * Ranges are considered in quality order, and the first one that resolves wins. A range that
     * asks for English or the wildcard stops the search and selects base names, so a client asking
     * for `en, ru;q=0.5` is not served Russian.
     *
     * @param header Raw header value, or null when the request carries none.
     * @return Locale id from [available], or null to read base English names.
     */
    public fun fromAcceptLanguage(header: String?): String? {
        val ranges = header.orEmpty()
            .split(',')
            .mapIndexedNotNull(::parseLanguageRange)
            .sortedWith(compareByDescending<LanguageRange> { it.quality }.thenBy { it.order })

        for (range in ranges) {
            if (isEnglishOrWildcard(range.tag)) {
                return null
            }

            resolve(range.tag)?.let { return it }
        }

        return null
    }

    /**
     * Parses one comma-separated `Accept-Language` range.
     * @param order Position in the header, ordering ranges of equal quality.
     * @param value Raw range, optionally with a `q` quality parameter.
     * @return Parsed range, or null when it is blank or refused with `q=0`.
     */
    private fun parseLanguageRange(order: Int, value: String): LanguageRange? {
        val parts = value.split(';').map { it.trim() }
        val tag = parts.first().ifEmpty { return null }
        val quality = parts
            .drop(1)
            .firstNotNullOfOrNull { parameter ->
                parameter.substringAfter("q=", missingDelimiterValue = "").toDoubleOrNull()
            } ?: 1.0

        if (quality <= 0.0) {
            return null
        }

        return LanguageRange(tag = tag, quality = quality, order = order)
    }

    /**
     * Tells whether a range selects base English names.
     * @param tag Language tag from the header.
     * @return True for English and for the wildcard.
     */
    private fun isEnglishOrWildcard(tag: String): Boolean {
        val normalized = tag.lowercase()
        return normalized == "*" || normalized == "en" || normalized.startsWith("en-")
    }

    /**
     * One range of an `Accept-Language` header.
     * @property tag Language tag.
     * @property quality Preference weight in 0.0..1.0.
     * @property order Position in the header.
     */
    private data class LanguageRange(
        val tag: String,
        val quality: Double,
        val order: Int,
    )

    /** The locales the bundled data is translated into. */
    public companion object {
        /** Every translation locale id the bundled data carries, as `data/locales.json` lists them. */
        public val SUPPORTED: List<String> = LOCALE_RECORDS.map { it.id }

        /**
         * Builds the locales an Atlas holds, keeping only selected translations of their names.
         * @param ids Selected locale ids, each one of [SUPPORTED].
         * @return The selected locales, in [SUPPORTED] order.
         */
        internal fun select(ids: Collection<String>): TranslationLocales {
            val selected = LOCALE_RECORDS.filter { it.id in ids }
            val kept = selected.map { it.id }
            return TranslationLocales(
                selected.map { record ->
                    TranslationLocale(
                        id = record.id,
                        languageCode = LanguageCode(record.languageId),
                        name = LocalizedName.of(
                            base = record.name,
                            translations = record.translations.filter { it.first in kept },
                            baseAliases = emptyList(),
                            translatedAliases = emptyList(),
                        ),
                        nativeName = record.nativeName,
                    )
                },
            )
        }
    }
}
