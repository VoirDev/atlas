package dev.voir.atlas.languages

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.FlagId
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.languages.wire.LanguagesWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The language dataset: ISO 639-1 languages with localized names.
 *
 * ```
 * val atlas = Atlas { install(Languages) }
 * atlas.languages["de"]
 * ```
 */
public object Languages : Dataset<LanguageCatalog>, DatasetInstallation<LanguageCatalog> {
    override val name: String = "languages"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<LanguageCatalog> get() = this

    override fun load(context: DatasetContext): LanguageCatalog {
        val wire = ProtoBuf.decodeFromByteArray<LanguagesWire>(EncodedData.decode(LanguagesEncoded.chunks))
        val languages = wire.languages.map { language ->
            Language(
                code = LanguageCode(language.id),
                name = context.localizedName(
                    base = language.name,
                    translations = language.translations.map { it.locale to it.name },
                ),
                nativeName = language.nativeName,
                flagId = language.flagId?.let(::FlagId),
            )
        }
        return LanguageCatalog(languages, context.locales)
    }
}

/**
 * Languages installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Languages] was not installed.
 */
public val Atlas.languages: LanguageCatalog get() = this[Languages]
