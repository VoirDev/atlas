# Locales

Every record has an English base name. Names in other languages come from the translation locales
listed in `TranslationLocales.SUPPORTED`.

## Selecting locales

By default an `Atlas` keeps every translation. To keep memory down, list the locales the application
reads; every other translation is dropped while datasets load:

```kotlin
val atlas = Atlas {
    locales("de", "pt-BR")
}

atlas.locales.available // ["de", "pt-BR"]
```

English is always kept and need not be listed. A tag that names no supported locale fails the build
with `IllegalArgumentException`.

`atlas.locales.all` describes each held locale as a `TranslationLocale`: its `id`, its
`languageCode`, its `name` as a `LocalizedName` in the held locales, and its `nativeName`. It is
what a language picker lists:

```kotlin
atlas.locales.all.map { it.nativeName }   // ["Deutsch", "Português (Brasil)"]
atlas.locales.all.first().name["pt-BR"]   // "Alemão"
```

## Reading names

A `LocalizedName` reads a name for any locale tag a caller supplies:

```kotlin
name.base      // "Germany"
name["de"]     // "Deutschland"
name["de-AT"]  // "Deutschland": falls back to the language
name["sv"]     // "Germany": no translation, reads the base name
name[null]     // "Germany"
```

Tags match regardless of case. A tag without an exact translation falls back to another locale of
its language, preferring the one spelled as the bare language: `pt-PT` reads `pt` before `pt-BR`,
and `zh-TW` reads `zh-CN`. `name.aliases(tag)` returns the other names people use, in the same
locale as the name.

## Resolving a caller's locale

`atlas.locales` resolves a tag or an HTTP `Accept-Language` header to one of the available locale
ids, or to `null` for English:

```kotlin
atlas.locales.resolve("pt-br")                          // "pt-BR"
atlas.locales.resolve("de-AT")                          // "de"
atlas.locales.fromAcceptLanguage("fr;q=0.4, de;q=0.9")  // "de"
atlas.locales.fromAcceptLanguage("en-US, de;q=0.5")     // null: English is preferred
```

Header ranges are tried in quality order. English or `*` stops the search, so a client that prefers
English is not served another language it also accepts.

## Ordering

Lists ordered by name use the platform's collator for the locale: `java.text.Collator` on JVM and
Android, Foundation on iOS, and `Intl.Collator` on JS and Wasm. Each ordering follows the rules
readers of that language expect, so the exact order of rare characters can differ slightly between
platforms.
