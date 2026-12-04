# Spring Boot

`atlas-spring-boot-starter` builds an `Atlas` bean from `atlas.*` properties in a Spring Boot 4.2
application, exposes the catalog of each installed dataset as a bean, and can serve the image files.

```kotlin
// build.gradle.kts
dependencies {
    implementation("dev.voir.atlas:atlas-spring-boot-starter:0.1.0")
    implementation("dev.voir.atlas:atlas-countries:0.1.0")
    implementation("dev.voir.atlas:atlas-currencies:0.1.0")
    implementation("dev.voir.atlas:atlas-states:0.1.0")
}
```

The starter brings `atlas-core` only. Add the module of every dataset the properties list.

## Properties

```yaml
atlas:
  datasets: [countries, currencies]   # datasets loaded whole
  states:
    countries: [US, DE]               # states of these countries; [ALL] for every country
  cities:
    countries: []                     # no cities
  locales: [de, fr]                   # translations to keep; empty keeps every one
  asset-base-url: https://cdn.example.com/atlas  # optional; self-hosted images
```

| Property | Meaning |
| --- | --- |
| `atlas.datasets` | Datasets loaded whole: `countries`, `currencies`, `regions`, `subregions`, `languages`, `timezones`, `central-banks`, `cryptos`, `flags`, `media-assets` |
| `atlas.states.countries` | Countries to load states for, or `ALL`; empty installs no states |
| `atlas.cities.countries` | Countries to load cities for, or `ALL`; empty installs no cities |
| `atlas.locales` | Translation locales to keep; empty keeps every one |
| `atlas.asset-base-url` | Where the image files are hosted; by default the hosted copy of this release's files, `https://atlas-assets.voir.dev/<hash>`; see [Flags and images](media.md) |
| `atlas.assets.serve` | Serve the `atlas-assets` files from this application; `false` by default |
| `atlas.assets.path` | Path the files are served under; `/atlas/assets` by default |

Every dataset loads at startup. Startup fails when the properties name an unknown dataset, a dataset
whose module is not on the classpath, or `states` or `cities` in `atlas.datasets` instead of by
their countries.

## Beans

- `Atlas`, unless the application declares its own.
- One catalog per dataset the properties install: `CountryCatalog`, `CurrencyCatalog`,
  `StateCatalog`, `CityCatalog`, `RegionCatalog`, `SubregionCatalog`, `LanguageCatalog`,
  `TimezoneCatalog`, `CentralBankCatalog`, `CryptoCatalog`, `FlagCatalog`, `MediaAssetCatalog`.

```kotlin
@Service
class PriceFormatter(private val currencies: CurrencyCatalog) {
    fun symbol(code: String) = currencies[code]?.symbol
}
```

An `AtlasCustomizer` bean adjusts the `Atlas` in code after the properties apply. A dataset it
installs has no catalog bean; read it from the `Atlas` bean.

```kotlin
@Bean
fun atlasCustomizer() = AtlasCustomizer { builder -> builder.install(Cities.forCountries(loadMarkets())) }
```

## Serving the image files

Add `dev.voir.atlas:atlas-assets` and turn serving on in a Spring MVC application:

```yaml
atlas:
  datasets: [flags]
  assets:
    serve: true
```

The files are served under `atlas.assets.path`, such as `/atlas/assets/flags/de_4x3.svg`, cached by
clients for one day. Unless `atlas.asset-base-url` is set, that path, under the servlet context
path, becomes the asset base URL, so image URLs point at this application. Startup fails when
serving is on and `atlas-assets` is not on the classpath.
