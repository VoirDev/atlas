# Countries

`atlas-countries` holds the 250 countries and territories of ISO 3166-1. Installing it loads every
country; their states and cities are separate datasets, described in
[States and cities](states-and-cities.md).

```kotlin
val atlas = Atlas { install(Countries) }
val countries = atlas.countries
```

## Looking up

```kotlin
countries["DE"]                  // by alpha-2 code, in any case
countries["DEU"]                 // by alpha-3 code
countries["276"]                 // by numeric code
countries[CountryCode("DE")]     // by typed alpha-2 code
```

`CountryCode` is defined in `atlas-core`. Its constructor rejects anything but two uppercase Latin
letters.

## Relations

A country references its region, subregion, currencies, languages and time zones by identifier.
Install those datasets to read the records themselves:

```kotlin
val germany = countries["DE"]!!
atlas.currencies[germany.currencyCodes.first()]   // needs atlas-currencies
```

The reverse lookups live here:

```kotlin
countries.byRegion("europe")
countries.bySubregion("western-europe")
countries.byCurrency("EUR")
countries.byLanguage("de")            // official or widely spoken
countries.byTimezone("Europe/Berlin")
countries.byCurrency("EUR", "de")     // in German alphabetical order
```

Each returns countries in English alphabetical order, or in the alphabetical order of the locale
passed, and an empty list for an unknown identifier.

## Listing and searching

- `countries.all` lists every country in English alphabetical order.
- `countries.sortedByName(locale)` lists them alphabetically by their name in a locale.
- `countries.search(query, limit)` matches, from strongest to weakest: names in every locale,
  aliases such as `USA` or `BRD`, alpha-2, alpha-3 and numeric codes, native names, calling codes
  and top-level domains.

```kotlin
countries.search("usa")             // United States, by alias
countries.search("czech republic")  // Czechia
countries.search("deu")             // Germany
```

## Fields

| Field | Meaning |
| --- | --- |
| `code` | ISO 3166-1 alpha-2 code |
| `alpha3Code`, `numericCode` | ISO 3166-1 alpha-3 and numeric codes |
| `name` | `LocalizedName` with aliases, in English and the held locales |
| `nativeName` | Name in the country's own language |
| `phoneCode` | International calling code without `+` |
| `topLevelDomain` | Country-code top-level domain, such as `.de` |
| `coordinates` | Approximate centre, as `Coordinates` |
| `flagId` | Flag of the country |
| `regionId`, `subregionId` | Where the country lies |
| `currencyCodes` | Currencies in use |
| `timezoneIds` | Time zones in use |
| `officialLanguageCodes`, `otherLanguageCodes` | Official and other widely spoken languages |
