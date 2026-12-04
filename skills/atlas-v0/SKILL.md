---
name: atlas-v0
description: Atlas 0.x (dev.voir.atlas) usage for world reference data compiled into Kotlin applications — countries, states, cities, regions, currencies, central banks, cryptocurrencies, languages, time zones, flags and images — on JVM, Android, iOS, JS, Wasm and Spring Boot. Covers repository and artifact setup, choosing datasets and locales, building one Atlas at startup, lookups, search, localized names, image hosting and the Spring Boot starter. Use when adding Atlas to a project, or writing, reviewing or debugging .kt or .kts code or application properties that use dev.voir.atlas.
---

# Atlas

> **Library version:** `dev.voir.atlas` 0.x, every artifact at the same version

Atlas compiles world reference data into the artifacts an application depends on. Data is decoded
in-process when the application builds an `Atlas`; there is no service to call, no network, no
database and no suspend function. Every call is synchronous and reads memory.

## Rules

1. **Depend only on the datasets the application reads.** Each dataset is its own artifact and
   brings `atlas-core`. Never add every module "just in case": `atlas-cities` alone is about 5 MB.
2. **Build one `Atlas` at startup and share it.** Building decodes the data; reading is cheap. Never
   build one per request, screen or call. After it is built, an `Atlas` is immutable and safe to
   read from any thread.
3. **Install exactly what is read.** Reading a dataset that was not installed throws
   `DatasetNotInstalledException`. States and cities install per country; install only the
   countries the application shows.
4. **Select locales.** Without `locales(...)`, every translation is kept. List the locales the
   application displays; English is always kept.
5. **Keep identifiers typed at boundaries.** Records reference each other by value classes from
   `atlas-core` (`CountryCode`, `CurrencyCode`, ...). Store and pass those codes, not records.
6. **Never use `@AtlasInternalApi` declarations.** They exist for Atlas's own dataset modules,
   change in any release, and fail to compile without an opt-in. Never add that opt-in in an
   application.
7. **Treat the data as reference data, not authority.** It is provided as-is; an application that
   needs legal or financial accuracy validates what it relies on.

## Setup

Atlas is published to GitHub Packages. Every artifact has the group `dev.voir.atlas` and the same
version. Repository, credentials and local builds: [reference/setup.md](reference/setup.md).

| Artifact | Dataset objects | Catalog accessor | Package |
| --- | --- | --- | --- |
| `atlas-core` | — | `Atlas`, `atlas.locales` | `dev.voir.atlas` |
| `atlas-countries` | `Countries` | `atlas.countries` | `dev.voir.atlas.countries` |
| `atlas-states` | `States.forCountries(...)` | `atlas.states` | `dev.voir.atlas.states` |
| `atlas-cities` | `Cities.forCountries(...)` | `atlas.cities` | `dev.voir.atlas.cities` |
| `atlas-regions` | `Regions`, `Subregions` | `atlas.regions`, `atlas.subregions` | `dev.voir.atlas.regions` |
| `atlas-currencies` | `Currencies` | `atlas.currencies` | `dev.voir.atlas.currencies` |
| `atlas-central-banks` | `CentralBanks` | `atlas.centralBanks` | `dev.voir.atlas.centralbanks` |
| `atlas-cryptos` | `Cryptos` | `atlas.cryptos` | `dev.voir.atlas.cryptos` |
| `atlas-languages` | `Languages` | `atlas.languages` | `dev.voir.atlas.languages` |
| `atlas-timezones` | `Timezones` | `atlas.timezones` | `dev.voir.atlas.timezones` |
| `atlas-media` | `Flags`, `MediaAssets` | `atlas.flags`, `atlas.mediaAssets` | `dev.voir.atlas.media` |
| `atlas-assets` | — (image files, a jar, not Kotlin) | — | — |
| `atlas-spring-boot-starter` | — (JVM only) | beans | `dev.voir.atlas.spring` |

Choose the guide for the project:

| Project | Read |
| --- | --- |
| Kotlin Multiplatform, Android, iOS, JS or Wasm app | [reference/multiplatform.md](reference/multiplatform.md) |
| JVM backend without Spring (Ktor, plain JVM) | [reference/jvm-backend.md](reference/jvm-backend.md) |
| Spring Boot 4.2+ backend | [reference/spring-boot.md](reference/spring-boot.md) |
| Showing flags or crypto logos | [reference/media.md](reference/media.md) |

## Building an Atlas

```kotlin
import dev.voir.atlas.Atlas
import dev.voir.atlas.cities.Cities
import dev.voir.atlas.countries.Countries
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.states.States

val atlas: Atlas = Atlas {
    install(Countries)                        // loaded whole
    install(Currencies)
    install(States.forCountries("US", "DE"))  // per country, ISO 3166-1 alpha-2
    install(Cities.forCountries(listOf("DE")))
    locales("de", "fr")                       // translations to keep; English always kept
    // image URLs point at https://atlas-assets.voir.dev/<hash> unless assetBaseUrl(...) is set
}
```

`AtlasBuilder` holds `install`, `locales` and `assetBaseUrl`. `States` and `Cities` have no
whole-dataset form: use `forCountries(vararg)`, `forCountries(Iterable)` or `forAllCountries()`.
A malformed code, an empty selection or a locale Atlas does not translate fails with
`IllegalArgumentException`; a well-formed country code the data lacks fails when the `Atlas` is
built. Installing the same dataset twice, such as two `States.forCountries` calls, throws
`IllegalArgumentException`: pass every country to one call. A later `locales` or `assetBaseUrl`
call replaces an earlier one.

`atlas.isInstalled(Countries)` tells whether a dataset is installed; `atlas[Countries]` is the
same catalog as `atlas.countries`. `atlas.dataVersion` is a `DataVersion` (`number`, `date`) of the
bundled data.

## Reading

Every catalog follows the same shape:

```kotlin
atlas.countries["DE"]                 // lookup by code or id, any case; null when unknown
atlas.countries[CountryCode("DE")]    // typed lookup
atlas.countries.all                   // every record, in the catalog's documented order
atlas.countries.sortedByName("de")    // alphabetical in a locale, collated for that language
atlas.countries.search("deutschland", limit = 5) // ranked; blank query returns empty
```

Relations go by identifier: a `Country` holds `currencyCodes`, so read the `Currency` from
`atlas.currencies`. Reverse lookups live in the dataset holding the forward reference, such as
`atlas.countries.byCurrency("EUR")`. Every catalog, record and field:
[reference/datasets.md](reference/datasets.md).

States and cities read only installed countries: `atlas.cities.byCountry("FR")` throws
`IllegalArgumentException` when France's cities were not installed. `countryCodes` on both
catalogs lists what was loaded.

## Names and locales

Every translated name is a `LocalizedName`: `name.base` is English, `name["de"]` reads a locale
with fallback (`de-AT` reads `de`; an untranslated locale reads English), `name[null]` reads
English, and `name.aliases(locale)` lists other names. `atlas.locales` is the `TranslationLocales`
of this `Atlas`: `available`, `all` as `TranslationLocale` records for a language picker,
`resolve(tag)` and `fromAcceptLanguage(header)`. `TranslationLocales.SUPPORTED` lists every
locale Atlas translates. Details: [reference/locales.md](reference/locales.md).

## Mistakes to avoid

- Building `Atlas` lazily inside a request handler or composable: the first caller pays the whole
  decode. Build it at startup, off the UI thread on mobile and web.
- Installing `Cities.forAllCountries()` in a mobile or web app: about 150,000 cities and 70 MB of
  heap on the JVM. Install the countries the user can pick.
- Comparing names to identify records. Compare codes; names change with locale and data releases.
- Formatting money with `Currency.symbol` alone. Atlas describes currencies; number formatting
  belongs to the platform's formatter, with `decimalDigits` as the minor unit.
- Expecting daylight saving time from `Timezone.utcOffset`: it is the standard offset. Use a time
  zone library with `Timezone.id`.
- Setting `assetBaseUrl` to the hosted copy by hand: it is the default, and a hand-copied URL
  drifts from the Atlas dependency when its images change. Set it only for self-hosted files, and
  upload each Atlas release's files there. See
  [reference/media.md](reference/media.md).
