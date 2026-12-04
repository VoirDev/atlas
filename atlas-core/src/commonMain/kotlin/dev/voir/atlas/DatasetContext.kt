package dev.voir.atlas

/**
 * Startup configuration a dataset builds its catalog with.
 *
 * Every localized name a dataset holds is created here, which is what guarantees that translations
 * outside the selected locales never reach memory.
 *
 * @property locales Translation locales the [Atlas] being built holds.
 * @property assetBaseUrl Where the image files are hosted, without a trailing slash: the hosted
 *   copy of this release's files unless the application set another location.
 */
@AtlasInternalApi
public class DatasetContext internal constructor(
    public val locales: TranslationLocales,
    public val assetBaseUrl: String,
) {
    /**
     * Builds a record's localized name, keeping only the selected locales.
     * @param base Base English name.
     * @param translations Locale id to translated name pairs; later duplicates are ignored.
     * @param baseAliases English aliases.
     * @param translatedAliases Locale id to alias list pairs; later duplicates are ignored.
     * @return Localized name for the record.
     */
    public fun localizedName(
        base: String,
        translations: List<Pair<String, String>>,
        baseAliases: List<String> = emptyList(),
        translatedAliases: List<Pair<String, List<String>>> = emptyList(),
    ): LocalizedName {
        val kept = locales.available
        return LocalizedName.of(
            base = base,
            translations = translations.filter { it.first in kept }.sortedBy { kept.indexOf(it.first) },
            baseAliases = baseAliases,
            translatedAliases = translatedAliases.filter { it.first in kept },
        )
    }
}
