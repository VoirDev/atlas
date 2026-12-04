package dev.voir.atlas.languages.wire

import kotlinx.serialization.Serializable

/**
 * Every language, as `atlas-languages` encodes them.
 * @property languages Languages in `data/languages.json` order.
 */
@Serializable
internal class LanguagesWire(
    val languages: List<LanguageWire> = emptyList(),
)

/**
 * One record of `data/languages.json`.
 * @property id ISO 639-1 code.
 * @property nativeName Name in the language itself.
 * @property name English name.
 * @property flagId Flag shown for the language, when it has one.
 * @property translations Names in translation locales.
 */
@Serializable
internal class LanguageWire(
    val id: String,
    val nativeName: String,
    val name: String,
    val flagId: String? = null,
    val translations: List<LanguageTranslationWire> = emptyList(),
)

/**
 * A language's name in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 */
@Serializable
internal class LanguageTranslationWire(
    val locale: String,
    val name: String,
)
