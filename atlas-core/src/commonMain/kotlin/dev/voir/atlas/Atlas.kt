package dev.voir.atlas

/**
 * Entry point to the reference data an application installs at startup.
 *
 * An instance is immutable and safe to share between threads. Create one with the [Atlas] builder
 * function and keep it for the life of the application: building it decodes every installed dataset.
 *
 * @property locales Translation locales this instance holds, and resolution of caller locale tags.
 */
public class Atlas internal constructor(
    public val locales: TranslationLocales,
    /** Loaded catalog of every installed dataset, keyed by the dataset that produced it. */
    private val catalogs: Map<Dataset<*>, Any>,
) {
    /** Release of the bundled data every dataset artifact was built from. */
    public val dataVersion: DataVersion get() = DATA_VERSION

    /**
     * Tells whether a dataset was installed.
     * @param dataset Dataset to check.
     * @return True when [get] returns its catalog.
     */
    public fun isInstalled(dataset: Dataset<*>): Boolean = dataset in catalogs

    /**
     * Returns the catalog of an installed dataset.
     *
     * Dataset artifacts also expose a shorter extension property, such as `atlas.currencies`.
     *
     * @param dataset Dataset to read.
     * @return The dataset's catalog.
     * @throws DatasetNotInstalledException When the dataset was not installed.
     */
    public operator fun <C : Any> get(dataset: Dataset<C>): C {
        val catalog = catalogs[dataset] ?: throw DatasetNotInstalledException(dataset.name)

        // The builder stores each dataset with the catalog its own installation loaded.
        @Suppress("UNCHECKED_CAST")
        return catalog as C
    }
}

/**
 * Builds an [Atlas] with the datasets and locales an application needs.
 *
 * ```
 * val atlas = Atlas {
 *     install(Currencies)
 *     install(Cities.forCountries("US", "DE"))
 *     locales("de", "fr")
 * }
 * ```
 *
 * @param configure Selects datasets and translation locales.
 * @return An instance holding every installed dataset, fully loaded.
 * @throws IllegalArgumentException When the configuration names an unknown locale or country, or
 * installs a dataset twice.
 */
public fun Atlas(configure: AtlasBuilder.() -> Unit): Atlas = AtlasBuilder().apply(configure).build()
