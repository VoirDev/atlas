# Currencies

`atlas-currencies` holds the ISO 4217 currencies: 155 records, including obsolete ones.

```kotlin
val atlas = Atlas { install(Currencies) }
val currencies = atlas.currencies
```

## Looking up

```kotlin
currencies["USD"]                 // by alphabetic code, in any case
currencies["840"]                 // by numeric code
currencies[CurrencyCode("USD")]   // by typed code
currencies["XXX"]                 // null
```

`CurrencyCode` is defined in `atlas-core`, so records of other datasets reference currencies without
depending on this artifact. Its constructor rejects anything but three uppercase Latin letters.

## Listing

- `currencies.all` lists every currency, most popular first. Currencies of equal popularity are in
  English alphabetical order.
- `currencies.sortedByName(locale)` lists them alphabetically by their name in a locale, collated
  for that language.

## Searching

`currencies.search(query, limit)` matches names in every locale, alphabetic and numeric codes,
native names and symbols:

```kotlin
currencies.search("dollar")        // USD first, then other dollars by popularity
currencies.search("€")             // EUR
currencies.search("japanese yne")  // JPY, despite the typo
```

Matching ignores case and accents. Exact matches rank above prefixes, prefixes above substrings,
and typo matches last. Equally relevant currencies are ordered by popularity. A blank query returns
an empty list.

## Fields

| Field | Meaning |
| --- | --- |
| `code` | ISO 4217 alphabetic code |
| `numericCode` | ISO 4217 numeric code, with leading zeros |
| `name` | `LocalizedName` in English and the held locales |
| `nativeName` | Name in the currency's own language |
| `symbol` | Currency sign |
| `decimalDigits` | Digits of the minor unit |
| `popularity` | Relative usage from 0 to 100 |
| `year`, `introducedDate` | When the currency was introduced, when known |
| `isObsolete`, `obsoleteAt`, `replacedBy` | Whether it is still issued, and what replaced it |
| `flagId` | Flag shown for the currency |

Obsolete currencies appear in lookups, lists and search like any other; filter on `isObsolete`
where only current ones are wanted. Dates are `kotlinx.datetime.LocalDate`.
