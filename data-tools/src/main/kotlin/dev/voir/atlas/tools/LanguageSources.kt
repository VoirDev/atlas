package dev.voir.atlas.tools

import dev.voir.atlas.languages.wire.LanguageWire
import dev.voir.atlas.languages.wire.LanguagesWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-languages`. */
object LanguageSources {
    /** Shape of an ISO 639-1 code. */
    private val CODE = Regex("[a-z]{2}")

    /**
     * Validates `languages.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the languages are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val languages = data.read("languages.json", ListSerializer(LanguageWire.serializer()))

        val problems = DataProblems()
        problems.uniqueIds("languages", languages.map { it.id })
        for (language in languages) {
            val what = "language ${language.id}"
            problems.expect(CODE.matches(language.id)) { "$what: id is not an ISO 639-1 code" }
            problems.resolves("$what flagId", language.flagId, data.flagIds)
            problems.translations(what, language.translations.map { it.locale }, data.localeIds)
        }
        problems.throwIfAny()

        val bytes = ProtoBuf.encodeToByteArray(LanguagesWire(languages))
        return listOf(GeneratedSource.encoded("dev.voir.atlas.languages", "LanguagesEncoded", "languages.json", bytes))
    }
}
