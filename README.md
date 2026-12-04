# Atlas

World reference data for Kotlin applications, as a library. Countries, states, cities, regions,
currencies, central banks, cryptocurrencies, languages, time zones, flags and translated names
are compiled into the artifacts an application depends on and read in-process: no service to call,
no database, no network at runtime.

- **Kotlin Multiplatform:** JVM, Android, iOS, JS and Wasm, from one dependency in shared code.
- **Pay for what you use:** every dataset is its own artifact, and an application decodes only the
  datasets, countries and languages it installs at startup.
- **Spring Boot starter:** an `Atlas` bean and one bean per dataset, configured from `atlas.*`
  properties.
- **Images included:** flags and cryptocurrency logos as SVG, PNG, WebP and JPEG, hosted for every
  release.
- **Agent skill:** a Claude Code plugin that teaches coding agents to set Atlas up correctly.

```kotlin
val atlas = Atlas {
    install(Countries)
    install(Currencies)
    install(Cities.forCountries("DE"))
    locales("de", "fr")
}

atlas.countries["DE"]?.name?.get("fr")      // "Allemagne"
atlas.currencies.search("euro", limit = 5)  // [EUR]
atlas.cities.byState("DE-BY", "de")         // Bavarian cities in German order
```

## Contents

- [Install](#install)
- [Use Atlas](#use-atlas)
- [Use Atlas with a coding agent](#use-atlas-with-a-coding-agent)
- [Datasets](#datasets)
- [Platforms](#platforms)
- [Documentation](#documentation)
- [Data notice](#data-notice)
- [Contributing](#contributing)

## Install

Atlas is published to GitHub Packages. GitHub Packages asks for credentials even for public
packages, so add the repository limited to the Atlas group:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository {
                maven("https://maven.pkg.github.com/VoirDev/atlas") {
                    name = "Atlas"
                    credentials(PasswordCredentials::class)
                }
            }
            filter { includeGroup("dev.voir.atlas") }
        }
    }
}
```

Then set the Gradle properties `AtlasUsername` (a GitHub user name) and `AtlasPassword` (a classic
personal access token with `read:packages`) in `~/.gradle/gradle.properties`, or on CI as
`ORG_GRADLE_PROJECT_AtlasUsername` and `ORG_GRADLE_PROJECT_AtlasPassword`.

Depend on the datasets the application reads, all at one version:

```toml
# gradle/libs.versions.toml
[versions]
atlas = "0.1.0"

[libraries]
atlas-countries = { module = "dev.voir.atlas:atlas-countries", version.ref = "atlas" }
atlas-currencies = { module = "dev.voir.atlas:atlas-currencies", version.ref = "atlas" }
```

```kotlin
// build.gradle.kts, or commonMain.dependencies in a multiplatform module
dependencies {
    implementation(libs.atlas.countries)   // each dataset brings atlas-core
    implementation(libs.atlas.currencies)
}
```

## Use Atlas

### Build one Atlas at startup

```kotlin
val atlas = Atlas {
    install(Countries)                         // datasets loaded whole
    install(Currencies)
    install(States.forCountries("US", "DE"))   // states and cities load per country
    install(Cities.forCountries("DE"))
    locales("de", "fr")                        // translations to keep; English is always kept
}
```

Building decodes every installed dataset, so build the `Atlas` once, at startup, and share it; on
Android, iOS and the web, build it off the main thread. Once built it is immutable, and every read
is a synchronous, thread-safe lookup in memory. Reading a dataset that was not installed throws
`DatasetNotInstalledException`.

### Read the data

Every dataset has a catalog with the same shape:

```kotlin
atlas.countries["DE"]                      // by code, in any case; null when unknown
atlas.countries[CountryCode("DE")]         // by typed code
atlas.countries.all                        // every record
atlas.countries.sortedByName("de")         // alphabetical in a locale
atlas.countries.search("deutschland")      // ranked, typo-tolerant search
atlas.countries.byCurrency("EUR")          // relations, by identifier
```

Records reference each other by identifier, such as a country's `currencyCodes`. Install the other
dataset to read the referenced record:

```kotlin
val germany = atlas.countries["DE"]!!
atlas.currencies[germany.currencyCodes.first()]?.symbol   // "€"
```

### Names in the user's language

Every translated name is a `LocalizedName` with fallback:

```kotlin
val name = atlas.countries["DE"]!!.name
name["de"]       // "Deutschland"
name["de-AT"]    // "Deutschland": falls back to the language
name["sv"]       // "Germany": untranslated, reads English

val locale = atlas.locales.fromAcceptLanguage("fr-CH, de;q=0.8")  // "fr"
```

See [Locales](docs/locales.md) for the 16 translated locales and how fallback works.

### Flags and logos

```kotlin
val atlas = Atlas { install(Flags) }
atlas.flags["de"]?.emoji             // "🇩🇪"
atlas.flags["de"]?.wide?.svg?.url    // "https://atlas-assets.voir.dev/<hash>/flags/de_4x3.svg"
```

Image URLs point at the files hosted at `https://atlas-assets.voir.dev/<hash>`, where `<hash>` is a hash of the images, so
URLs change only when an image does. They are served with a one-year immutable cache. To host the
files yourself, take them from the `atlas-assets` artifact or the release zip and set
`assetBaseUrl(...)`. See [Flags and images](docs/media.md).

### Spring Boot

```kotlin
dependencies {
    implementation(libs.atlas.spring.boot.starter)
    implementation(libs.atlas.countries)
    implementation(libs.atlas.currencies)
}
```

```yaml
atlas:
  datasets: [countries, currencies]
  states:
    countries: [US]
  locales: [de, fr]
```

```kotlin
@Service
class PriceFormatter(private val currencies: CurrencyCatalog) {
    fun symbol(code: String): String? = currencies[code]?.symbol
}
```

See [Spring Boot](docs/spring-boot.md) for every property, `AtlasCustomizer`, and serving the
image files from the application.

## Use Atlas with a coding agent

Atlas ships an agent skill, `atlas-v0`, that tells a coding agent how to set Atlas up and use it
correctly on each platform: which artifacts to add, how to build and share the `Atlas`, which
datasets and locales to install, how to read names in the user's language, how image URLs work,
and the mistakes to avoid.

### Claude Code

Install the `atlas` plugin once:

```text
/plugin marketplace add VoirDev/atlas
```

```text
/plugin install atlas@atlas
```

Claude Code then loads the skill whenever a task involves Atlas. Ask in your own words:

- "Add Atlas to this Spring Boot service and expose a country picker endpoint in German and French."
- "Show a currency selector with flags in the shared module of this KMP app."
- "Load the states and cities of the countries we ship to, and search cities as the user types."

When a release changes the guidance, it raises the plugin version, and `/plugin` updates it.

### Other agents

The skill is plain Markdown: [`skills/atlas-v0/SKILL.md`](skills/atlas-v0/SKILL.md), with topic
guides under [`skills/atlas-v0/reference/`](skills/atlas-v0/reference/). Point the agent at it from
the project's agent instructions, for example in `AGENTS.md`:

```markdown
This project uses Atlas (dev.voir.atlas) for reference data. Before changing code that uses it,
read https://github.com/VoirDev/atlas/blob/main/skills/atlas-v0/SKILL.md and the reference file
for this platform.
```

### Without an agent

The documentation below covers everything the skill does, written for people: start with the
pages of the datasets you need, then the page for your platform.

## Datasets

| Artifact | Contents | Read with |
| --- | --- | --- |
| `atlas-countries` | 250 ISO 3166-1 countries and territories | `install(Countries)`, `atlas.countries` |
| `atlas-states` | 5,060 first-level subdivisions, per country | `install(States.forCountries(...))`, `atlas.states` |
| `atlas-cities` | About 150,000 cities, per country | `install(Cities.forCountries(...))`, `atlas.cities` |
| `atlas-regions` | 6 regions and 23 subregions | `install(Regions)`, `install(Subregions)` |
| `atlas-currencies` | 155 ISO 4217 currencies | `install(Currencies)`, `atlas.currencies` |
| `atlas-central-banks` | 182 central banks and monetary authorities | `install(CentralBanks)`, `atlas.centralBanks` |
| `atlas-cryptos` | 250 cryptocurrencies | `install(Cryptos)`, `atlas.cryptos` |
| `atlas-languages` | 183 ISO 639-1 languages | `install(Languages)`, `atlas.languages` |
| `atlas-timezones` | 418 IANA time zones | `install(Timezones)`, `atlas.timezones` |
| `atlas-media` | 252 flags and the metadata of 642 images | `install(Flags)`, `install(MediaAssets)` |
| `atlas-assets` | The image files, as a jar for the classpath | Self-hosting only |
| `atlas-spring-boot-starter` | Spring Boot 4.2+ auto-configuration (JVM) | `atlas.*` properties |

`atlas-core`, which every dataset brings, holds the `Atlas` builder, `LocalizedName`, translation
locales, and the identifier types records reference each other by (`CountryCode`,
`CurrencyCode`, ...). `atlas.dataVersion` tells which release of the data an application carries.

## Platforms

| Platform | Targets | Notes |
| --- | --- | --- |
| JVM | `jvm` | Java 21 or later |
| Android | `android` | `minSdk` 23 |
| iOS | `iosArm64`, `iosSimulatorArm64` | Keep Atlas types behind the shared module's own API to Swift |
| JS, Wasm | `js`, `wasmJs`, browser and Node.js | Datasets add to the bundle; install only what the app shows |
| Spring Boot | 4.2 or later | JVM only |

Each dataset adds its data to the app: `atlas-cities` about 5 MB, `atlas-states` about 450 KB,
every other dataset under 150 KB. Alphabetical ordering uses each platform's collator. See
[Compatibility](docs/compatibility.md).

## Documentation

| Datasets | Setup and topics |
| --- | --- |
| [Countries](docs/countries.md) | [Spring Boot](docs/spring-boot.md) |
| [States and cities](docs/states-and-cities.md) | [Locales](docs/locales.md) |
| [Regions](docs/regions.md) | [Flags and images](docs/media.md) |
| [Currencies](docs/currencies.md) | [Compatibility](docs/compatibility.md) |
| [Central banks](docs/central-banks.md) | [Agent skill](skills/atlas-v0/SKILL.md) |
| [Cryptocurrencies](docs/cryptos.md) | [Changelog](CHANGELOG.md) |
| [Languages](docs/languages.md) | [Releasing](docs/releasing.md) |
| [Time zones](docs/timezones.md) | |

## Data notice

World data changes over time and can be difficult to keep perfectly accurate. Some records may be
incomplete, outdated, or inaccurate. Atlas is provided as-is, without warranties about data
correctness, completeness, or fitness for a specific use case. Corrections are welcome through
issues and pull requests.

## Contributing

`data/` holds the source JSON of every dataset and `assets/` the images. The build validates the
data and encodes it into the dataset modules, so nothing generated is committed. Check a change
with:

```bash
./ci/verify
```

It builds and tests every module on every target the machine can build, checks the API dumps and
the agent skill's coverage, and builds a separate consumer project against the staged artifacts.
[AGENTS.md](AGENTS.md) describes the repository layout and conventions, and
[Releasing](docs/releasing.md) the CI and release process.

```text
atlas-core/    Atlas builder, localized names, identifiers
atlas-*/       One module per dataset, plus the Spring Boot starter and atlas-assets
data/          Source JSON datasets
assets/        Flag and cryptocurrency images
data-tools/    Build-time program that validates data/ and encodes it
asset-tools/   Scripts that generate image metadata and country aliases
build-logic/   Gradle convention plugins
skills/        The atlas-v0 agent skill, shipped as the atlas Claude Code plugin
samples/       A consumer build against the published artifacts
ci/            Verification and release scripts
docs/          Documentation
VERSION        The release version
```

## License

Apache License 2.0. See [LICENSE](LICENSE).
