# Cryptocurrencies

`atlas-cryptos` holds 250 widely used cryptocurrencies.

```kotlin
val atlas = Atlas { install(Cryptos) }
val cryptos = atlas.cryptos
```

## Looking up

```kotlin
cryptos["btc"]                // by identifier or ticker symbol, in any case
cryptos[CryptoId("btc")]
```

## Listing and searching

- `cryptos.all` lists every cryptocurrency, most popular first, and alphabetically within one
  popularity.
- `cryptos.search(query, limit)` matches names, ticker symbols and identifiers. Equally relevant
  results are ordered by popularity.

Names and descriptions are not translated.

## Fields

| Field | Meaning |
| --- | --- |
| `id` | Stable identifier |
| `code` | Ticker symbol as the data spells it |
| `name` | Name |
| `description` | English description, when there is one |
| `websiteUrl` | Official website, when known |
| `introducedYear` | Year it launched |
| `decimalDigits` | Digits of its smallest unit |
| `logoId` | `MediaAssetId` of its logo, when it has one |
| `popularity` | Relative usage from 0 to 100 |
