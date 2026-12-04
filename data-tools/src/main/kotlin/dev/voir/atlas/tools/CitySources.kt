package dev.voir.atlas.tools

import dev.voir.atlas.cities.wire.CitiesWire
import dev.voir.atlas.cities.wire.StateCitiesWire
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-cities`, one encoding per country. */
object CitySources {
    /**
     * Validates the cities and encodes them per country, grouped by state.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the cities are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val problems = DataProblems()
        val cities = data.countries.flatMap { file -> file.states.flatMap { it.cities } }
        problems.uniqueIds("cities", cities.map { it.id.toString() })
        for (city in cities) {
            val what = "city ${city.id}"
            problems.expect(city.id > 0) { "$what: id must be positive" }
            problems.coordinates(what, city.latitude, city.longitude)
            problems.translations(what, city.translations.map { it.locale }, data.localeIds)
        }
        problems.throwIfAny()

        val bytes = data.countries.associate { file ->
            val groups = file.states.filter { it.cities.isNotEmpty() }.map { StateCitiesWire(it.state.id, it.cities) }
            file.country.id to ProtoBuf.encodeToByteArray(CitiesWire(groups))
        }
        return GeneratedSource.encodedPerCountry(
            "dev.voir.atlas.cities",
            "CitiesEncoded",
            "the cities in data/countries/<code>/data.json",
            bytes,
        )
    }
}
