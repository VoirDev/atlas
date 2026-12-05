# Changelog

All notable changes to Atlas are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-12-05

### Added

- The `atlas` Claude Code plugin with the `atlas-v0` skill: setup, datasets, locales, images and
  Spring Boot for coding agents in consuming projects.
- `atlas-core`, published for JVM, Android, iOS, JS and Wasm.
- `Atlas { }` builder that installs datasets and selects translation locales, and
  `DatasetNotInstalledException` for reading a dataset that was not installed.
- `Atlas.dataVersion`, the release number and date of the bundled data.
- `LocalizedName` with locale fallback and aliases, and `TranslationLocales` resolving locale tags
  and `Accept-Language` headers and describing each held locale as a `TranslationLocale`.
- Identifiers shared across datasets: `CountryCode`, `CurrencyCode`, `LanguageCode`, `RegionId`,
  `SubregionId`, `StateId`, `TimezoneId`, `FlagId` and `MediaAssetId`, and `Coordinates`.
- `atlas-currencies` with `Currencies` and `CurrencyCatalog`: lookup by alphabetic or numeric code,
  popularity and alphabetical ordering, and typo-tolerant search.
- `atlas-countries` with `Countries` and `CountryCatalog`: lookup by any ISO 3166-1 code, relations
  by region, subregion, currency, language and time zone, and search over names and aliases.
- `atlas-states` and `atlas-cities`, installed per country with `forCountries` or
  `forAllCountries`.
- `atlas-regions` with `Regions` and `Subregions`, `atlas-languages` with `Languages`,
  `atlas-timezones` with `Timezones`, `atlas-central-banks` with `CentralBanks`, and
  `atlas-cryptos` with `Cryptos`.
- `atlas-media` with `Flags` and `MediaAssets`: flags with their emoji and square and wide images,
  and every image's SVG and raster files with sizes, paths and URLs.
- Image URLs point at the hosted image files, `https://atlas-assets.voir.dev/<hash>`, named after a
  hash of the images so they change only when an image does; `AtlasBuilder.assetBaseUrl` points
  them at self-hosted files instead.
- `atlas-assets`, the image files as a jar, and as a zip for the GitHub Release.
- `atlas-spring-boot-starter` for Spring Boot 4: an `Atlas` bean configured from `atlas.*`
  properties, a bean per installed catalog, `AtlasCustomizer`, and serving of the `atlas-assets`
  files.
