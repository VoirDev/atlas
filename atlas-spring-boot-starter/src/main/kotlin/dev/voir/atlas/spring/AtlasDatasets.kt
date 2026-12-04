package dev.voir.atlas.spring

import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.centralbanks.CentralBanks
import dev.voir.atlas.cities.Cities
import dev.voir.atlas.countries.Countries
import dev.voir.atlas.cryptos.Cryptos
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.languages.Languages
import dev.voir.atlas.media.Flags
import dev.voir.atlas.media.MediaAssets
import dev.voir.atlas.regions.Regions
import dev.voir.atlas.regions.Subregions
import dev.voir.atlas.states.States
import dev.voir.atlas.timezones.Timezones
import org.springframework.util.ClassUtils

/**
 * The datasets the starter can install, and how `atlas.*` properties select them.
 *
 * Dataset modules are optional dependencies: each dataset object is touched only after its class is
 * found on the classpath, so an application carries only the modules it lists.
 */
internal object AtlasDatasets {
    /** Name of the per-country state dataset. */
    const val STATES = "states"

    /** Name of the per-country city dataset. */
    const val CITIES = "cities"

    /** Value of a country list that selects every country. */
    private const val ALL_COUNTRIES = "ALL"

    /**
     * A dataset the starter can install.
     * @property artifact Artifact holding it, for error messages.
     * @property className Its dataset object, tested for on the classpath before use.
     */
    private class Entry(val artifact: String, val className: String)

    /** Datasets loaded whole, by name. */
    private val WHOLE: Map<String, Entry> = linkedMapOf(
        "countries" to Entry("atlas-countries", "dev.voir.atlas.countries.Countries"),
        "currencies" to Entry("atlas-currencies", "dev.voir.atlas.currencies.Currencies"),
        "regions" to Entry("atlas-regions", "dev.voir.atlas.regions.Regions"),
        "subregions" to Entry("atlas-regions", "dev.voir.atlas.regions.Subregions"),
        "languages" to Entry("atlas-languages", "dev.voir.atlas.languages.Languages"),
        "timezones" to Entry("atlas-timezones", "dev.voir.atlas.timezones.Timezones"),
        "central-banks" to Entry("atlas-central-banks", "dev.voir.atlas.centralbanks.CentralBanks"),
        "cryptos" to Entry("atlas-cryptos", "dev.voir.atlas.cryptos.Cryptos"),
        "flags" to Entry("atlas-media", "dev.voir.atlas.media.Flags"),
        "media-assets" to Entry("atlas-media", "dev.voir.atlas.media.MediaAssets"),
    )

    /** Datasets loaded per country, by name. */
    private val PER_COUNTRY: Map<String, Entry> = linkedMapOf(
        STATES to Entry("atlas-states", "dev.voir.atlas.states.States"),
        CITIES to Entry("atlas-cities", "dev.voir.atlas.cities.Cities"),
    )

    /**
     * Normalizes the names listed in `atlas.datasets`.
     * @param names Names as configured.
     * @return Trimmed, lowercase, distinct names.
     */
    fun listed(names: List<String>): List<String> = names.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()

    /**
     * Resolves the configured datasets into installations.
     * @param properties The `atlas.*` properties.
     * @param classLoader Class loader the dataset modules are looked up in.
     * @return Installations in the order the properties list them, states and cities last.
     * @throws IllegalStateException When a dataset is unknown, its module is missing, or states or
     *   cities are listed in `atlas.datasets` instead of by their countries.
     */
    fun installations(properties: AtlasProperties, classLoader: ClassLoader?): List<DatasetInstallation<*>> {
        val whole = listed(properties.datasets).map { name ->
            check(name !in PER_COUNTRY) {
                "'$name' is loaded per country: list its countries in atlas.$name.countries instead of atlas.datasets."
            }
            val entry = checkNotNull(WHOLE[name]) {
                "Unknown dataset '$name' in atlas.datasets. Atlas has: ${WHOLE.keys.joinToString()}."
            }
            requirePresent(name, entry, classLoader)
            wholeInstallation(name)
        }

        val perCountry = listOf(STATES to properties.states, CITIES to properties.cities)
            .filter { (_, list) -> list.countries.isNotEmpty() }
            .map { (name, list) ->
                requirePresent(name, PER_COUNTRY.getValue(name), classLoader)
                perCountryInstallation(name, list.countries)
            }

        return whole + perCountry
    }

    /**
     * Fails unless a dataset's module is on the classpath.
     * @param name Dataset name.
     * @param entry The dataset.
     * @param classLoader Class loader to look in.
     * @throws IllegalStateException When the module is missing.
     */
    private fun requirePresent(name: String, entry: Entry, classLoader: ClassLoader?) {
        check(ClassUtils.isPresent(entry.className, classLoader)) {
            "Dataset '$name' is configured, but dev.voir.atlas:${entry.artifact} is not on the classpath."
        }
    }

    /**
     * Returns the installation of a dataset loaded whole. Touches only that dataset's class.
     * @param name A name from [WHOLE].
     * @return The installation.
     */
    private fun wholeInstallation(name: String): DatasetInstallation<*> = when (name) {
        "countries" -> Countries
        "currencies" -> Currencies
        "regions" -> Regions
        "subregions" -> Subregions
        "languages" -> Languages
        "timezones" -> Timezones
        "central-banks" -> CentralBanks
        "cryptos" -> Cryptos
        "flags" -> Flags
        "media-assets" -> MediaAssets
        else -> error("Unknown dataset '$name'.")
    }

    /**
     * Returns the installation of a per-country dataset. Touches only that dataset's class.
     * @param name [STATES] or [CITIES].
     * @param countries Alpha-2 codes, or [ALL_COUNTRIES] alone.
     * @return The installation.
     * @throws IllegalStateException When `ALL` is mixed with country codes.
     */
    private fun perCountryInstallation(name: String, countries: List<String>): DatasetInstallation<*> {
        val all = countries.any { it.trim().equals(ALL_COUNTRIES, ignoreCase = true) }
        check(!all || countries.size == 1) { "atlas.$name.countries lists $ALL_COUNTRIES with other countries." }
        return when (name) {
            STATES -> if (all) States.forAllCountries() else States.forCountries(countries)
            CITIES -> if (all) Cities.forAllCountries() else Cities.forCountries(countries)
            else -> error("Unknown per-country dataset '$name'.")
        }
    }
}
