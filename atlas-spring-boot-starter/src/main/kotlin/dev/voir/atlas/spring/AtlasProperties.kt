package dev.voir.atlas.spring

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Configuration of the auto-configured [dev.voir.atlas.Atlas], under `atlas.*`.
 *
 * ```yaml
 * atlas:
 *   datasets: [countries, currencies]
 *   states.countries: [US, DE]
 *   cities.countries: [ALL]
 *   locales: [de, fr]
 *   asset-base-url: https://cdn.example.com/atlas  # optional
 * ```
 */
@ConfigurationProperties("atlas")
public class AtlasProperties {
    /**
     * Datasets loaded whole, by name: `countries`, `currencies`, `regions`, `subregions`,
     * `languages`, `timezones`, `central-banks`, `cryptos`, `flags` and `media-assets`. The
     * application depends on each listed dataset's module.
     */
    public var datasets: List<String> = emptyList()

    /** Countries to load states for; empty installs no states. */
    public var states: CountryList = CountryList()

    /** Countries to load cities for; empty installs no cities. */
    public var cities: CountryList = CountryList()

    /** Translation locales to keep, such as `de` and `pt-BR`; empty keeps every one. */
    public var locales: List<String> = emptyList()

    /**
     * Where the image files are hosted. Defaults to [Assets.path] under the servlet context path
     * while [Assets.serve] is on, and otherwise to the hosted copy of this Atlas release's files,
     * `https://atlas-assets.voir.dev/<hash>`.
     */
    public var assetBaseUrl: String? = null

    /** Serving the `atlas-assets` image files from this application. */
    public var assets: Assets = Assets()

    /** Countries a per-country dataset loads. */
    public class CountryList {
        /** ISO 3166-1 alpha-2 codes, or the single value `ALL` for every country. */
        public var countries: List<String> = emptyList()
    }

    /** Serving the `atlas-assets` image files from this application. */
    public class Assets {
        /** Whether to serve the files of the `atlas-assets` jar on the classpath. */
        public var serve: Boolean = false

        /** Path the files are served under. */
        public var path: String = "/atlas/assets"
    }
}
