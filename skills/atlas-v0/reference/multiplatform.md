# Kotlin Multiplatform, Android, iOS, JS and Wasm

Atlas publishes every dataset for `android`, `jvm`, `iosArm64`, `iosSimulatorArm64`, `js` and
`wasmJs`. Shared code depends on it from `commonMain`; Gradle picks each target's artifact.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.atlas.countries)
            implementation(libs.atlas.currencies)
        }
    }
}
```

Use `implementation`, and `api` only when the module's own public API returns Atlas types.

## Owning the Atlas

Build one `Atlas` per process, in shared code, and hand it to the code that reads it through the
application's dependency injection or a single owner object:

```kotlin
// commonMain
class ReferenceData {
    val atlas: Atlas = Atlas {
        install(Countries)
        install(Currencies)
        locales("de", "fr")
    }
}
```

Building decodes every installed dataset synchronously, so its cost lands on whichever thread
builds it. On Android, iOS and the web, build it off the main thread, once, before the first
screen that reads it:

```kotlin
val referenceData: Deferred<ReferenceData> =
    applicationScope.async(Dispatchers.Default) { ReferenceData() }
```

After that, reads are fast enough for the main thread. A screen that needs it before it is ready
shows its loading state; it never builds a second `Atlas`.

Decoding cost grows with what is installed and with the translations kept. Cities are by far the
largest dataset and pay for every translation they keep: Russia's cities with every locale
take about 2–3 s to load on iOS and JS in debug builds. Keep `locales(...)` to the languages the
app ships, and install cities only for the countries the user can choose.

## App size

Each dataset compiles its data into the artifact, so it adds to the app binary or JS bundle:

| Artifact | Approximate size |
| --- | --- |
| `atlas-cities` | 5 MB |
| `atlas-states` | 450 KB |
| `atlas-countries` | 150 KB |
| `atlas-media` | 120 KB (metadata only; image files are separate) |
| every other dataset | under 120 KB each |

Depend on `atlas-cities` only when the app shows cities. Shrinkers (R8, Kotlin/JS dead code
elimination) cannot drop data of an artifact the app depends on, so the dependency list decides
the size.

## Android

The `android` target is an Android library variant with `minSdk` 23. An Android-only app depends on
the artifacts directly:

```kotlin
dependencies {
    implementation(libs.atlas.countries)
}
```

Build the `Atlas` in the `Application` or the dependency graph's singleton scope, off the main
thread. Name ordering uses `java.text.Collator`.

## iOS

Kotlin/Native compiles Atlas into the shared framework. Keep Atlas types inside Kotlin: expose the
app's own models to Swift rather than exporting Atlas classes with `export(...)`, so the Swift API
does not change when Atlas does.

```kotlin
// commonMain: what Swift sees
data class CountryOption(val code: String, val name: String, val flag: String)

fun ReferenceData.countryOptions(locale: String?): List<CountryOption> =
    atlas.countries.sortedByName(locale).map { country ->
        CountryOption(
            code = country.code.value,
            name = country.name[locale],
            flag = atlas.flags[country.flagId]?.emoji.orEmpty(), // needs install(Flags)
        )
    }
```

Pass the user's language from Swift (`Locale.preferredLanguages.first`) through
`atlas.locales.resolve(tag)` to get the locale id to read names in. Name ordering uses
Foundation's collation.

## JS and Wasm

Atlas works in the browser and in Node.js for both `js` and `wasmJs`. Build the `Atlas` once at
startup; in a browser, before rendering the views that read it. Keep `locales(...)` and the list
of datasets small, since both decide bundle size and startup time. Name ordering uses
`Intl.Collator`.

A web app that shows flags or logos needs the image files hosted; see [media.md](media.md).

## Platform differences

- Alphabetical orders follow each platform's collator, so the placement of rare characters can
  differ slightly between platforms. Never rely on an exact order in shared tests across
  platforms beyond common letters.
- Everything else (lookups, search ranking, fallbacks) behaves the same on every target.
