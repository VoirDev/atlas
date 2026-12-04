package dev.voir.atlas.cities

import dev.voir.atlas.Atlas
import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CountrySelection
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.StateId
import dev.voir.atlas.cities.wire.CitiesWire
import dev.voir.atlas.index.EncodedData
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The city dataset: cities grouped by the state they lie in.
 *
 * Cities are loaded per country. Install them for the countries an application needs, or for every
 * country explicitly:
 *
 * ```
 * val atlas = Atlas { install(Cities.forCountries("US")) }
 * atlas.cities.byState("US-DE")
 * ```
 */
public object Cities : Dataset<CityCatalog> {
    override val name: String = "cities"

    /**
     * Loads the cities of the listed countries.
     * @param countryCodes ISO 3166-1 alpha-2 codes in any case, such as `US`.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     * @throws IllegalArgumentException When no code is listed or a code is malformed. A well-formed
     *   code the data does not have fails when the Atlas is built.
     */
    public fun forCountries(vararg countryCodes: String): DatasetInstallation<CityCatalog> =
        forCountries(countryCodes.asList())

    /**
     * Loads the cities of the listed countries.
     * @param countryCodes ISO 3166-1 alpha-2 codes in any case, such as `US`.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     * @throws IllegalArgumentException When no code is listed or a code is malformed. A well-formed
     *   code the data does not have fails when the Atlas is built.
     */
    public fun forCountries(countryCodes: Iterable<String>): DatasetInstallation<CityCatalog> =
        Installation(CountrySelection.of(countryCodes))

    /**
     * Loads the cities of every country, about 150,000 of them.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     */
    public fun forAllCountries(): DatasetInstallation<CityCatalog> = Installation(CountrySelection.ALL)

    /**
     * Loads the cities of a selection of countries.
     * @param selection Countries to load cities for.
     */
    private class Installation(private val selection: CountrySelection) : DatasetInstallation<CityCatalog> {
        /** The city dataset. */
        override val dataset: Dataset<CityCatalog> get() = Cities

        override fun load(context: DatasetContext): CityCatalog {
            val countryCodes = selection.resolve(CitiesEncoded.countryCodes)
            val cities = countryCodes.flatMap { code ->
                val countryCode = CountryCode(code)
                val wire = ProtoBuf.decodeFromByteArray<CitiesWire>(EncodedData.decode(CitiesEncoded.chunks(code)))
                wire.states.flatMap { state ->
                    val stateId = StateId(state.stateId)
                    state.cities.map { city ->
                        City(
                            id = CityId(city.id),
                            countryCode = countryCode,
                            stateId = stateId,
                            name = context.localizedName(
                                base = city.name,
                                translations = city.translations.map { it.locale to it.name },
                            ),
                            coordinates = Coordinates(city.latitude, city.longitude),
                        )
                    }
                }
            }
            return CityCatalog(cities, countryCodes.map(::CountryCode), context.locales)
        }
    }
}

/**
 * Cities installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Cities] was not installed.
 */
public val Atlas.cities: CityCatalog get() = this[Cities]
