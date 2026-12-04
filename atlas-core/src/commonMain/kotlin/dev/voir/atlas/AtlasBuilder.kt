package dev.voir.atlas

/**
 * Collects the configuration of an [Atlas] while it is being built.
 *
 * Only installed datasets are decoded and held in memory, and only the selected translation locales
 * are kept in them, which is what keeps an application that needs little data light.
 */
public class AtlasBuilder internal constructor() {
    /** Installations to load, keyed by the dataset each loads, in installation order. */
    private val installations = LinkedHashMap<Dataset<*>, DatasetInstallation<*>>()

    /** Translation locales to keep, or null to keep every one the data has. */
    private var selectedLocales: List<String>? = null

    /** Where the image files are hosted, without a trailing slash. */
    private var assetBaseUrl: String = DEFAULT_ASSET_BASE_URL

    /**
     * Installs a dataset so that [Atlas.get] can read it.
     * @param installation A dataset such as `Currencies`, or a selection such as
     * `Cities.forCountries("US")`.
     * @throws IllegalArgumentException When the same dataset is installed twice.
     */
    public fun install(installation: DatasetInstallation<*>) {
        val dataset = installation.dataset
        require(dataset !in installations) { "Dataset '${dataset.name}' is installed twice." }
        installations[dataset] = installation
    }

    /**
     * Keeps only these translation locales; names in every other language are dropped at startup.
     *
     * English is the base language every record carries, so it is always kept and need not be
     * listed. Without this call every translation is kept. A later call replaces an earlier one.
     *
     * @param tags Locale ids as [TranslationLocales.SUPPORTED] spells them, in any case.
     * @throws IllegalArgumentException When a tag names no supported locale.
     */
    public fun locales(vararg tags: String) {
        selectedLocales = tags.mapNotNull { tag ->
            if (tag.equals(BASE_LOCALE, ignoreCase = true)) {
                return@mapNotNull null
            }

            requireNotNull(TranslationLocales.SUPPORTED.firstOrNull { it.equals(tag, ignoreCase = true) }) {
                "Unknown locale '$tag'. Atlas has: $BASE_LOCALE, ${TranslationLocales.SUPPORTED.joinToString()}."
            }
        }
    }

    /**
     * Sets where the image files are hosted, so image records can give full URLs.
     *
     * The location holds the `flags/` and `cryptos/` folders of the `atlas-assets` artifact at its
     * root. Without this call images point at the hosted copy of this release's files,
     * `https://atlas-assets.voir.dev/<hash>`, named after a hash of the files. A later call replaces
     * an earlier one.
     *
     * @param baseUrl Absolute URL such as `https://cdn.example.com/atlas`, or a path such as
     *   `/assets` for files served by the application itself. A trailing slash is ignored.
     * @throws IllegalArgumentException When [baseUrl] is blank.
     */
    public fun assetBaseUrl(baseUrl: String) {
        val trimmed = baseUrl.trim().trimEnd('/')
        require(trimmed.isNotEmpty()) { "Asset base URL must not be blank: '$baseUrl'" }
        assetBaseUrl = trimmed
    }

    /**
     * Loads every installed dataset.
     * @return The configured instance.
     */
    internal fun build(): Atlas {
        val selected = selectedLocales
        val locales = TranslationLocales.select(selected ?: TranslationLocales.SUPPORTED)
        val context = DatasetContext(locales, assetBaseUrl)

        return Atlas(
            locales = locales,
            catalogs = installations.mapValues { (_, installation) -> installation.load(context) },
        )
    }

    private companion object {
        /** Language every record's base name is written in. */
        const val BASE_LOCALE = "en"
    }
}

/**
 * The hosted copy of this release's image files, which images point at by default. The folder is
 * named after the files' hash, so releases that change no image share it.
 */
internal const val DEFAULT_ASSET_BASE_URL: String = "https://atlas-assets.voir.dev/$ASSETS_HASH"
