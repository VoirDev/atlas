package dev.voir.atlas

/**
 * One locale Atlas translates names into, described for a language picker.
 *
 * @property id Locale id as [TranslationLocales.SUPPORTED] spells it, such as `pt-BR`.
 * @property languageCode Language the locale is a form of.
 * @property name The locale's name in English and in every locale the Atlas holds.
 * @property nativeName The locale's name in its own language, such as `Deutsch`.
 */
public class TranslationLocale internal constructor(
    public val id: String,
    public val languageCode: LanguageCode,
    public val name: LocalizedName,
    public val nativeName: String,
) {
    /** @return `TranslationLocale(pt-BR)`. */
    override fun toString(): String = "TranslationLocale($id)"
}

/**
 * A translation locale as `data/locales.json` declares it, before locale selection.
 * @property id Locale id.
 * @property languageId ISO 639-1 code of the locale's language.
 * @property name English name.
 * @property nativeName Name in the locale's own language.
 * @property translations Locale id to translated name pairs.
 */
internal class LocaleRecord(
    val id: String,
    val languageId: String,
    val name: String,
    val nativeName: String,
    val translations: List<Pair<String, String>>,
)
