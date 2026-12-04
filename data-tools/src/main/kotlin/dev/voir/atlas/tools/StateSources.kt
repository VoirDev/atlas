package dev.voir.atlas.tools

import dev.voir.atlas.states.wire.StatesWire
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-states`, one encoding per country. */
object StateSources {
    /**
     * Validates the states and encodes them per country.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the states are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val problems = DataProblems()
        problems.uniqueIds("states", data.countries.flatMap { file -> file.states.map { it.state.id } })
        for (file in data.countries) {
            for (state in file.states.map { it.state }) {
                val what = "state ${state.id}"
                problems.expect(state.id.startsWith("${file.country.id}-")) {
                    "$what: id does not start with its country code ${file.country.id}"
                }
                problems.expect((state.latitude == null) == (state.longitude == null)) {
                    "$what: latitude and longitude must both be present or both absent"
                }
                if (state.latitude != null && state.longitude != null) {
                    problems.coordinates(what, state.latitude, state.longitude)
                }
                problems.translations(what, state.translations.map { it.locale }, data.localeIds)
            }
        }
        problems.throwIfAny()

        val bytes = data.countries.associate { file ->
            file.country.id to ProtoBuf.encodeToByteArray(StatesWire(file.states.map { it.state }))
        }
        return GeneratedSource.encodedPerCountry(
            "dev.voir.atlas.states",
            "StatesEncoded",
            "the states in data/countries/<code>/data.json",
            bytes,
        )
    }
}
