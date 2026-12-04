# Languages

`atlas-languages` holds 183 ISO 639-1 languages.

```kotlin
val atlas = Atlas { install(Languages) }
val languages = atlas.languages
```

## Looking up

```kotlin
languages["de"]                  // by ISO 639-1 code, in any case
languages[LanguageCode("de")]    // by typed code
languages["xx"]                  // null
```

`LanguageCode` is defined in `atlas-core`. Its constructor rejects anything but two lowercase Latin
letters.

## Listing and searching

- `languages.all` lists every language in English alphabetical order.
- `languages.sortedByName(locale)` lists them alphabetically by their name in a locale.
- `languages.search(query, limit)` matches names in every locale, codes and native names:
  `search("deutsch")` finds German.

## Fields

| Field | Meaning |
| --- | --- |
| `code` | ISO 639-1 code |
| `name` | `LocalizedName` in English and the held locales |
| `nativeName` | Name in the language itself |
| `flagId` | Flag shown for the language, or null when no single flag represents it |
