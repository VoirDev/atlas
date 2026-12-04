package dev.voir.atlas.tools

import dev.voir.atlas.cities.wire.CityWire
import dev.voir.atlas.countries.wire.CountryWire
import dev.voir.atlas.states.wire.StateWire
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

/**
 * The JSON files under `data/`, parsed on first use.
 *
 * Parsing is strict: a field the wire classes do not declare fails the build, so the data cannot
 * carry values the published artifacts would silently drop.
 *
 * @param root The `data/` directory.
 */
class DataDirectory(private val root: File) {
    /** Translation locale ids `locales.json` declares, in its order. */
    val localeIds: List<String> by lazy { ids("locales.json") }

    /** Flag identifiers `flags.json` declares. */
    val flagIds: Set<String> by lazy { ids("flags.json").toSet() }

    /** Media asset identifiers `media_assets.json` declares. */
    val mediaAssetIds: Set<String> by lazy { ids("media_assets.json").toSet() }

    /** Currency codes `currencies.json` declares. */
    val currencyIds: Set<String> by lazy { ids("currencies.json").toSet() }

    /** Language codes `languages.json` declares. */
    val languageIds: Set<String> by lazy { ids("languages.json").toSet() }

    /** Time zone identifiers `timezones.json` declares. */
    val timezoneIds: Set<String> by lazy { ids("timezones.json").toSet() }

    /** Region identifiers `regions.json` declares. */
    val regionIds: Set<String> by lazy { ids("regions.json").toSet() }

    /** Subregion identifiers `regions.json` declares, each with the region it belongs to. */
    val subregionRegions: Map<String, String> by lazy {
        array("regions.json").flatMap { region ->
            val regionId = region.jsonObject.getValue("id").jsonPrimitive.content
            region.jsonObject.getValue("subregions").jsonArray.map { it.id() to regionId }
        }.toMap()
    }

    /** Every country file, split into the parts each dataset encodes, sorted by country code. */
    internal val countries: List<CountryFile> by lazy {
        root.resolve("countries").listFiles().orEmpty()
            .map { it.resolve("data.json") }
            .filter { it.isFile }
            .map { parseCountry(STRICT.parseToJsonElement(it.readText()).jsonObject) }
            .sortedBy { it.country.id }
    }

    /**
     * Parses one file into wire classes.
     * @param file File name relative to `data/`.
     * @param deserializer Wire shape of the file.
     * @return The parsed content.
     */
    fun <T> read(file: String, deserializer: DeserializationStrategy<T>): T =
        STRICT.decodeFromString(deserializer, root.resolve(file).readText())

    /**
     * Reads the `id` of every record in a file.
     * @param file File name relative to `data/`.
     * @return Record identifiers in file order.
     */
    private fun ids(file: String): List<String> = array(file).map { it.id() }

    /**
     * Reads a file holding a JSON array.
     * @param file File name relative to `data/`.
     * @return The array's elements.
     */
    private fun array(file: String): JsonArray = STRICT.parseToJsonElement(root.resolve(file).readText()) as JsonArray

    /**
     * Splits a country file into its country, its states and their cities, each parsed strictly.
     * @param json The file's content.
     * @return The parsed parts.
     */
    private fun parseCountry(json: JsonObject): CountryFile {
        val states = json.getValue("states").jsonArray.map { stateJson ->
            val state = stateJson.jsonObject
            StateFile(
                state = STRICT.decodeFromJsonElement(StateWire.serializer(), JsonObject(state - "cities")),
                cities = state["cities"]?.jsonArray.orEmpty()
                    .map { STRICT.decodeFromJsonElement(CityWire.serializer(), it) },
            )
        }
        return CountryFile(
            country = STRICT.decodeFromJsonElement(CountryWire.serializer(), JsonObject(json - "states")),
            states = states,
        )
    }

    /** @return This record's `id` field. */
    private fun JsonElement.id(): String = jsonObject.getValue("id").jsonPrimitive.content

    private companion object {
        /** JSON settings that reject unknown fields and coerce nothing. */
        val STRICT = Json
    }
}

/**
 * One file under `data/countries/`, split into the parts each dataset encodes.
 * @property country The country's own fields.
 * @property states Its states with their cities.
 */
internal class CountryFile(
    val country: CountryWire,
    val states: List<StateFile>,
)

/**
 * One state of a country file.
 * @property state The state's own fields.
 * @property cities Its cities.
 */
internal class StateFile(
    val state: StateWire,
    val cities: List<CityWire>,
)
