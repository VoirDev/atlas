# Locales and names

Every record has an English base name. Translations exist for the locales in
`TranslationLocales.SUPPORTED`: `de`, `es`, `fa`, `fr`, `hr`, `it`, `ja`, `ko`, `nl`, `pl`, `pt`,
`pt-BR`, `ru`, `tr`, `uk`, `zh-CN`. English is the base and is never listed.

## Choosing locales

`locales(...)` keeps only the listed translations and drops the rest while datasets load. Without
it, every translation is kept, which costs memory and startup time, most of all with cities.

```kotlin
val atlas = Atlas {
    install(Countries)
    locales("de", "pt-BR")   // the languages the application ships
}
atlas.locales.available       // ["de", "pt-BR"]
```

A tag outside `SUPPORTED` throws `IllegalArgumentException`. An application that supports a
language Atlas does not translate leaves it out and shows English names for it.

## Reading a name

`LocalizedName`:

```kotlin
name.base        // "Germany"
name["de"]       // "Deutschland"
name["de-AT"]    // "Deutschland": falls back to the language
name["sv"]       // "Germany": no translation, the base name
name[null]       // "Germany"
name.aliases("de") // other names people use, in that locale
```

Tags match in any case. A tag without an exact translation falls back to another locale of its
language, preferring the bare language: `pt-PT` reads `pt` before `pt-BR`; `zh-TW` reads `zh-CN`.
Reading a locale that was dropped by `locales(...)` reads the base name.

Records whose names are not translated (central banks, cryptocurrencies, flag captions) hold plain
`String` names.

## The user's locale

`atlas.locales` is the `TranslationLocales` of this `Atlas`. Resolve whatever the platform gives
to one available locale id, or `null` for English, once, and read every name with it:

```kotlin
atlas.locales.resolve("pt-br")                          // "pt-BR"
atlas.locales.resolve("de-AT")                          // "de"
atlas.locales.fromAcceptLanguage("fr;q=0.4, de;q=0.9")  // "de"
atlas.locales.fromAcceptLanguage("en-US, de;q=0.5")     // null: English is preferred
```

`fromAcceptLanguage` tries ranges in quality order; English or `*` stops the search, so a client
that prefers English is not served another language it also accepts.

## Language pickers

`atlas.locales.all` lists each held locale as a `TranslationLocale`: `id`, `languageCode`,
`name` (a `LocalizedName` in the held locales) and `nativeName`.

```kotlin
atlas.locales.all.map { it.nativeName }   // ["Deutsch", "Português (Brasil)"]
```

## Ordering

`sortedByName(locale)` and the locale argument of `by*` lists sort with the platform's collator for
that locale: `java.text.Collator` on JVM and Android, Foundation on iOS, `Intl.Collator` on JS and
Wasm. Orders of rare characters can differ slightly between platforms.
