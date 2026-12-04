# Regions

`atlas-regions` holds two datasets: 6 continental regions, such as Europe, and the 23 subregions
they divide into, such as Western Europe.

```kotlin
val atlas = Atlas {
    install(Regions)
    install(Subregions)
}
```

## Looking up

```kotlin
atlas.regions["europe"]                      // by identifier, in any case
atlas.regions[RegionId("europe")]
atlas.subregions["western-europe"]
atlas.subregions.byRegion("europe")          // the region's subregions
atlas.subregions.byRegion("europe", "de")    // the same, in German alphabetical order
```

`RegionId` and `SubregionId` are defined in `atlas-core`, so countries reference them without
depending on this artifact.

## Listing and searching

- `all` lists every record in English alphabetical order.
- `sortedByName(locale)` lists them alphabetically by their name in a locale.
- `search(query, limit)` matches names in every locale: `atlas.regions.search("europa")` finds
  Europe.

## Fields

| Record | Field | Meaning |
| --- | --- | --- |
| `Region` | `id` | Region identifier, such as `europe` |
| | `name` | `LocalizedName` in English and the held locales |
| | `wikiDataId` | Wikidata item, such as `Q46` |
| `Subregion` | `id` | Subregion identifier, such as `western-europe` |
| | `regionId` | Region it belongs to |
| | `name` | `LocalizedName` in English and the held locales |
| | `wikiDataId` | Wikidata item |
