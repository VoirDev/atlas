# Time zones

`atlas-timezones` holds 418 IANA time zones with their standard offsets.

```kotlin
val atlas = Atlas { install(Timezones) }
val timezones = atlas.timezones
```

## Looking up

```kotlin
timezones["Europe/Paris"]                // by IANA name, in any case
timezones[TimezoneId("Europe/Paris")]
timezones["Europe/Paris"]?.utcOffset     // 1h
```

`TimezoneId` is defined in `atlas-core`, so countries reference time zones without depending on
this artifact.

## Listing and searching

- `timezones.all` lists every zone from the westernmost offset to the easternmost, and by IANA name
  within one offset.
- `timezones.sortedByName(locale)` lists them alphabetically by the name of their time in a locale.
- `timezones.search(query, limit)` matches time names in every locale, IANA names and
  abbreviations: `search("cet")` finds the zones on Central European Time.

## Fields

| Field | Meaning |
| --- | --- |
| `id` | IANA zone name |
| `name` | Name of the zone's standard time, such as `Central European Standard Time`, as a `LocalizedName` |
| `utcOffset` | Standard offset from UTC, as a `kotlin.time.Duration` |
| `utcOffsetName` | Standard offset spelled as `UTC+01:00` |
| `abbreviation` | Abbreviation of the standard time, such as `CET` |
| `exemplarCity` | City the zone is named for |

Offsets describe standard time. Daylight saving time is not modeled; use a time zone library such as
`kotlinx-datetime` with the `id` to compute the offset at a given instant.
