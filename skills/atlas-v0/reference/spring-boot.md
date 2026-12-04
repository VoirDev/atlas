# Spring Boot

`atlas-spring-boot-starter` builds the `Atlas` bean from `atlas.*` properties in a Spring Boot 4.2+
application on Java 21+, registers one catalog bean per installed dataset, and can serve the image
files. It is JVM only.

```kotlin
dependencies {
    implementation(libs.atlas.spring.boot.starter)
    implementation(libs.atlas.countries)
    implementation(libs.atlas.currencies)
    implementation(libs.atlas.states)
}
```

The starter brings `atlas-core` only, and never a Spring Boot version: the application's Boot
version applies. Add the artifact of every dataset the properties list.

## Properties

`AtlasProperties` binds `atlas.*`:

```yaml
atlas:
  datasets: [countries, currencies]   # datasets loaded whole
  states:
    countries: [US, DE]               # states of these countries; [ALL] for every country
  cities:
    countries: []                     # no cities
  locales: [de, fr]                   # translations to keep; empty keeps every one
  asset-base-url: https://cdn.example.com/atlas  # optional; self-hosted images
  assets:
    serve: false
    path: /atlas/assets
```

| Property | Meaning |
| --- | --- |
| `atlas.datasets` | Datasets loaded whole: `countries`, `currencies`, `regions`, `subregions`, `languages`, `timezones`, `central-banks`, `cryptos`, `flags`, `media-assets` |
| `atlas.states.countries` | Countries to load states for, or `ALL`; empty installs no states |
| `atlas.cities.countries` | Countries to load cities for, or `ALL`; empty installs no cities |
| `atlas.locales` | Translation locales to keep; empty keeps every one |
| `atlas.asset-base-url` | Where the image files are hosted; by default the hosted copy of this release's files, `https://atlas-assets.voir.dev/<hash>` |
| `atlas.assets.serve` | Serve the `atlas-assets` files from this application; `false` by default |
| `atlas.assets.path` | Path the files are served under; `/atlas/assets` by default |

Every dataset loads at startup. Startup fails, naming the problem, when the properties list an
unknown dataset, a dataset whose artifact is not on the classpath, or `states` or `cities` in
`atlas.datasets` rather than under their own `countries` property.

## Beans

`AtlasAutoConfiguration` registers the `Atlas` bean unless the application declares its own.
`AtlasCatalogAutoConfiguration` registers a catalog bean for each dataset the properties install:
`CountryCatalog`, `CurrencyCatalog`, `StateCatalog`, `CityCatalog`, `RegionCatalog`,
`SubregionCatalog`, `LanguageCatalog`, `TimezoneCatalog`, `CentralBankCatalog`, `CryptoCatalog`,
`FlagCatalog` and `MediaAssetCatalog`. Inject the catalog a class reads, not the whole `Atlas`:

```kotlin
@Service
class PriceFormatter(private val currencies: CurrencyCatalog) {
    fun symbol(code: String): String? = currencies[code]?.symbol
}
```

An `AtlasCustomizer` bean changes the builder in code after the properties apply, for selections
known only at runtime. A dataset it installs gets no catalog bean; read it from the `Atlas` bean.

```kotlin
@Bean
fun atlasCustomizer(markets: MarketRepository) = AtlasCustomizer { builder ->
    builder.install(Cities.forCountries(markets.countryCodes()))
}
```

A dataset installed by both the properties and a customizer fails startup as installed twice.

## Serving the image files

`AtlasAssetsAutoConfiguration` serves the `atlas-assets` jar from a Spring MVC application when
`atlas.assets.serve` is `true`:

```kotlin
dependencies {
    runtimeOnly(libs.atlas.assets)
}
```

```yaml
atlas:
  datasets: [flags]
  assets:
    serve: true
```

Files are served under `atlas.assets.path`, such as `/atlas/assets/flags/de_4x3.svg`, with a
one-day public cache. Unless `atlas.asset-base-url` is set, that path under the servlet context
path becomes the asset base URL, so image URLs point at this application. Startup fails when
serving is on and `atlas-assets` is missing. Serving from the application suits internal tools and
small services; behind real traffic, put the files on a CDN instead ([media.md](media.md)).

## Tests

A `@SpringBootTest` loads the real data. Keep test properties to the datasets the test reads, so
contexts start fast; slice tests that do not touch Atlas can exclude the starter's
auto-configurations or set `atlas.datasets` empty.
