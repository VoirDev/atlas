package dev.voir.atlas.states

import dev.voir.atlas.Atlas
import dev.voir.atlas.Coordinates
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CountrySelection
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.StateId
import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.states.wire.StatesWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The state dataset: first-level subdivisions of countries, such as US states or German Länder.
 *
 * States are loaded per country. Install them for the countries an application needs, or for every
 * country explicitly:
 *
 * ```
 * val atlas = Atlas { install(States.forCountries("US", "DE")) }
 * atlas.states.byCountry("US")
 * ```
 */
public object States : Dataset<StateCatalog> {
    override val name: String = "states"

    /**
     * Loads the states of the listed countries.
     * @param countryCodes ISO 3166-1 alpha-2 codes in any case, such as `US`.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     * @throws IllegalArgumentException When no code is listed or a code is malformed. A well-formed
     *   code the data does not have fails when the Atlas is built.
     */
    public fun forCountries(vararg countryCodes: String): DatasetInstallation<StateCatalog> =
        forCountries(countryCodes.asList())

    /**
     * Loads the states of the listed countries.
     * @param countryCodes ISO 3166-1 alpha-2 codes in any case, such as `US`.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     * @throws IllegalArgumentException When no code is listed or a code is malformed. A well-formed
     *   code the data does not have fails when the Atlas is built.
     */
    public fun forCountries(countryCodes: Iterable<String>): DatasetInstallation<StateCatalog> =
        Installation(CountrySelection.of(countryCodes))

    /**
     * Loads the states of every country.
     * @return The installation to pass to [dev.voir.atlas.AtlasBuilder.install].
     */
    public fun forAllCountries(): DatasetInstallation<StateCatalog> = Installation(CountrySelection.ALL)

    /**
     * Loads the states of a selection of countries.
     * @param selection Countries to load states for.
     */
    private class Installation(private val selection: CountrySelection) : DatasetInstallation<StateCatalog> {
        /** The state dataset. */
        override val dataset: Dataset<StateCatalog> get() = States

        override fun load(context: DatasetContext): StateCatalog {
            val countryCodes = selection.resolve(StatesEncoded.countryCodes)
            val states = countryCodes.flatMap { code ->
                val wire = ProtoBuf.decodeFromByteArray<StatesWire>(EncodedData.decode(StatesEncoded.chunks(code)))
                wire.states.map { state ->
                    State(
                        id = StateId(state.id),
                        countryCode = CountryCode(code),
                        name = context.localizedName(
                            base = state.name,
                            translations = state.translations.map { it.locale to it.name },
                        ),
                        code = state.stateCode,
                        type = state.type,
                        coordinates = if (state.latitude != null && state.longitude != null) {
                            Coordinates(state.latitude, state.longitude)
                        } else {
                            null
                        },
                    )
                }
            }
            return StateCatalog(states, countryCodes.map(::CountryCode), context.locales)
        }
    }
}

/**
 * States installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [States] was not installed.
 */
public val Atlas.states: StateCatalog get() = this[States]
