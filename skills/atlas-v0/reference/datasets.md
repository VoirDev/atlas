# Datasets

Every catalog is read from an `Atlas` that installed its dataset. Lookups by string ignore case and
return `null` for an unknown code. Lists ordered "by name" use English when the locale is `null`.
`search(query, limit = null)` ranks exact matches above prefixes, prefixes above substrings and
typo matches last, ignores case and accents, and returns an empty list for a blank query.

Identifier types live in `atlas-core` when other datasets reference them (`CountryCode`,
`CurrencyCode`, `LanguageCode`, `RegionId`, `SubregionId`, `StateId`, `TimezoneId`, `FlagId`,
`MediaAssetId`), and in their own artifact otherwise (`CityId`, `CentralBankId`, `CryptoId`). Each
is a value class with a `value`. The constructors of `CountryCode` (two uppercase letters),
`CurrencyCode` (three uppercase letters) and `LanguageCode` (two lowercase letters) reject other
input with `IllegalArgumentException`; validate user input before wrapping it, or use the string
lookups.

`Coordinates` holds `latitude` and `longitude` in degrees.

## Countries — `atlas-countries`

`install(Countries)`; `atlas.countries` is a `CountryCatalog` of 250 ISO 3166-1 records.

```kotlin
countries["DE"]; countries["DEU"]; countries["276"]; countries[CountryCode("DE")]
countries.byRegion("europe"); countries.bySubregion("western-europe")
countries.byCurrency("EUR"); countries.byLanguage("de"); countries.byTimezone("Europe/Berlin")
countries.byCurrency("EUR", "de")   // any by* takes a locale for the order
countries.all; countries.sortedByName("de"); countries.search("usa")
```

`by*` accept the identifier as a string or its typed form and return an empty list for an unknown
one. Search covers names in every locale, aliases (`USA`, `BRD`), codes, native names, calling
codes and top-level domains.

`Country`: `code`, `alpha3Code`, `numericCode`, `name` (`LocalizedName`), `nativeName`,
`phoneCode` (no `+`), `topLevelDomain`, `coordinates`, `flagId`, `regionId`, `subregionId`,
`currencyCodes` (main first), `timezoneIds`, `officialLanguageCodes`, `otherLanguageCodes`.

## States — `atlas-states`

`install(States.forCountries("US", "DE"))` or `States.forAllCountries()`; `atlas.states` is a
`StateCatalog` of first-level subdivisions.

```kotlin
states["US-CA"]; states[StateId("US-CA")]
states.byCountry("US"); states.byCountry("DE", "de")
states.countryCodes                 // countries whose states were loaded
states.all; states.sortedByName("de"); states.search("bavaria")
```

`byCountry` throws `IllegalArgumentException` for a country that was not installed.

`State`: `id` (`StateId`, such as `US-CA`), `countryCode`, `name`, `code` (within the country,
nullable), `type` (such as `state`, nullable), `coordinates` (nullable).

## Cities — `atlas-cities`

`install(Cities.forCountries("DE"))` or `Cities.forAllCountries()`; `atlas.cities` is a
`CityCatalog`. About 150,000 cities in all; the United States alone has about 20,000.

```kotlin
cities[27540]; cities[CityId(27540)]
cities.byState("DE-BY"); cities.byCountry("DE", "de")
cities.countryCodes
cities.all; cities.sortedByName("de"); cities.search("munich", limit = 10)
```

`byCountry` and `byState` throw `IllegalArgumentException` when the country was not installed.
`City`: `id` (`CityId`, numeric), `countryCode`, `stateId`, `name`, `coordinates`.

## Regions and subregions — `atlas-regions`

`install(Regions)` and `install(Subregions)`; `atlas.regions` is a `RegionCatalog` (6 regions),
`atlas.subregions` a `SubregionCatalog` (23).

```kotlin
atlas.regions["europe"]; atlas.regions[RegionId("europe")]
atlas.subregions["western-europe"]; atlas.subregions.byRegion("europe", "de")
```

`Region`: `id`, `name`, `wikiDataId`. `Subregion`: `id`, `regionId`, `name`, `wikiDataId`.

## Currencies — `atlas-currencies`

`install(Currencies)`; `atlas.currencies` is a `CurrencyCatalog` of 155 ISO 4217 currencies,
obsolete ones included.

```kotlin
currencies["USD"]; currencies["840"]; currencies[CurrencyCode("USD")]
currencies.all                        // most popular first
currencies.sortedByName("de"); currencies.search("dollar"); currencies.search("€")
```

`Currency`: `code`, `numericCode`, `name`, `nativeName`, `symbol`, `decimalDigits`, `popularity`
(0–100), `year`, `introducedDate`, `isObsolete`, `obsoleteAt`, `replacedBy`, `flagId`. Dates are
`kotlinx.datetime.LocalDate`. Filter on `isObsolete` where only current currencies belong.

## Central banks — `atlas-central-banks`

`install(CentralBanks)`; `atlas.centralBanks` is a `CentralBankCatalog` of 182 banks. Names are
English only.

```kotlin
banks["deutsche-bundesbank"]; banks[CentralBankId("deutsche-bundesbank")]
banks.byCountry("US"); banks.byCurrency("EUR"); banks.all; banks.search("bundesbank")
```

`CentralBank`: `id`, `name`, `nativeName` (nullable), `websiteUrl`, `establishmentYear`,
`countryCodes`, `currencyCodes`.

## Cryptocurrencies — `atlas-cryptos`

`install(Cryptos)`; `atlas.cryptos` is a `CryptoCatalog` of 250 cryptocurrencies. Names are not
translated.

```kotlin
cryptos["btc"]; cryptos[CryptoId("btc")]; cryptos.all; cryptos.search("ether")
```

`Crypto`: `id`, `code` (ticker), `name`, `description`, `websiteUrl`, `introducedYear`,
`decimalDigits`, `logoId` (`MediaAssetId`, nullable), `popularity`.

## Languages — `atlas-languages`

`install(Languages)`; `atlas.languages` is a `LanguageCatalog` of 183 ISO 639-1 languages.

```kotlin
languages["de"]; languages[LanguageCode("de")]; languages.search("deutsch")
```

`Language`: `code`, `name`, `nativeName`, `flagId` (nullable: no single flag for some languages).

These are languages as data. The locales Atlas translates names into are a separate, smaller list:
`TranslationLocales.SUPPORTED` ([locales.md](locales.md)).

## Time zones — `atlas-timezones`

`install(Timezones)`; `atlas.timezones` is a `TimezoneCatalog` of 418 IANA zones.

```kotlin
timezones["Europe/Paris"]; timezones[TimezoneId("Europe/Paris")]
timezones.all                          // west to east, then by id
timezones.sortedByName("de"); timezones.search("cet")
```

`Timezone`: `id`, `name` (name of its standard time), `utcOffset` (`kotlin.time.Duration`,
standard time), `utcOffsetName` (`UTC+01:00`), `abbreviation`, `exemplarCity`. Daylight saving time
is not modeled; compute offsets at an instant with a time zone library and `id`.

## Flags and images — `atlas-media`

`install(Flags)` and `install(MediaAssets)`; `atlas.flags` is a `FlagCatalog`,
`atlas.mediaAssets` a `MediaAssetCatalog`. See [media.md](media.md).

## Writing a dataset

`Dataset` and `DatasetInstallation` are the interfaces dataset objects implement. Applications use
the objects Atlas ships and never implement them: loading data goes through `@AtlasInternalApi`
declarations.
