package dev.voir.atlas.languages

import dev.voir.atlas.FlagId
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.LocalizedName

/**
 * A language, as ISO 639-1 defines it.
 *
 * One instance exists per language in an [dev.voir.atlas.Atlas]; compare languages by [code].
 *
 * @property code ISO 639-1 code, such as `de`.
 * @property name Name in English and in every translation locale the Atlas holds.
 * @property nativeName Name in the language itself, such as `Deutsch`.
 * @property flagId Flag shown for the language, or null when no single flag represents it.
 */
public class Language internal constructor(
    public val code: LanguageCode,
    public val name: LocalizedName,
    public val nativeName: String,
    public val flagId: FlagId?,
) {
    /** @return `Language(de)`. */
    override fun toString(): String = "Language($code)"
}
