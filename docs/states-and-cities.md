# States and cities

`atlas-states` holds 5,060 first-level subdivisions of countries, such as US states or German
Länder. `atlas-cities` holds about 150,000 cities, grouped by state.

## Installing per country

Both datasets are loaded per country, and neither has a default: list the countries the application
needs, or choose every country explicitly.

```kotlin
val atlas = Atlas {
    install(Countries)                       // every country, as a list
    install(States.forCountries("US", "DE")) // states of two countries
    install(Cities.forCountries("DE"))       // cities of one
}
```

`forAllCountries()` loads every country. Codes are ISO 3166-1 alpha-2, in any case. A malformed
code or an empty list fails at once with `IllegalArgumentException`; a well-formed code the data
does not have fails when the `Atlas` is built.

Reading a country whose states or cities were not installed throws `IllegalArgumentException`,
so a missing selection surfaces instead of reading as an empty list. `countryCodes` lists the
countries that were loaded.

On the JVM, the cities of the United States, about 20,000, load in roughly 130 ms. All 150,000
cities load in about 600 ms and hold about 70 MB of heap.

## States

```kotlin
val states = atlas.states
states["US-CA"]                  // by identifier, in any case
states[StateId("US-CA")]
states.byCountry("US")           // in English alphabetical order
states.byCountry("DE", "de")     // in German alphabetical order
states.search("bavaria")
```

`all`, `sortedByName(locale)` and `search(query, limit)` cover every loaded state. Search matches
names in every locale and state codes.

| Field | Meaning |
| --- | --- |
| `id` | `StateId`, prefixed with the country code, such as `US-CA` |
| `countryCode` | Country the state belongs to |
| `name` | `LocalizedName` in English and the held locales |
| `code` | Code within its country, such as `CA`, when it has one |
| `type` | Kind of subdivision as the data names it, such as `state` or `province`, when known |
| `coordinates` | Approximate centre, when known |

## Cities

```kotlin
val cities = atlas.cities
cities[27540]                    // Munich, by numeric identifier
cities[CityId(27540)]
cities.byState("DE-BY")          // Bavarian cities, in English alphabetical order
cities.byCountry("DE", "de")     // German cities, in German alphabetical order
cities.search("munich")
```

`all`, `sortedByName(locale)` and `search(query, limit)` cover every loaded city. Orderings and
groupings are built the first time they are read, so a large selection does not sort at startup.

| Field | Meaning |
| --- | --- |
| `id` | Numeric `CityId` |
| `countryCode` | Country the city lies in |
| `stateId` | State the city lies in |
| `name` | `LocalizedName` in English and the held locales |
| `coordinates` | Location |
