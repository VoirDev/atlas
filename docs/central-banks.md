# Central banks

`atlas-central-banks` holds 182 central banks and monetary authorities with the countries they serve
and the currencies they issue.

```kotlin
val atlas = Atlas { install(CentralBanks) }
val banks = atlas.centralBanks
```

## Looking up

```kotlin
banks["deutsche-bundesbank"]                 // by identifier, in any case
banks[CentralBankId("deutsche-bundesbank")]
banks.byCountry("US")                        // [federal-reserve]
banks.byCurrency("EUR")                      // the Eurosystem's national banks
```

## Listing and searching

- `banks.all` lists every bank in alphabetical order of its name.
- `banks.search(query, limit)` matches English and native names: `search("bundesbank")`.

Bank names are not translated.

## Fields

| Field | Meaning |
| --- | --- |
| `id` | Bank identifier |
| `name` | English name |
| `nativeName` | Name in the bank's own language, when known |
| `websiteUrl` | Official website, when known |
| `establishmentYear` | Year the bank was founded, when known |
| `countryCodes` | Countries the bank serves; empty for territories outside ISO 3166-1 |
| `currencyCodes` | Currencies the bank issues |
