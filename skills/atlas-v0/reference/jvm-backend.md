# JVM backends

A JVM service depends on the dataset artifacts directly; Gradle resolves their `-jvm` variants.
Spring Boot applications use the starter instead: [spring-boot.md](spring-boot.md).

```kotlin
dependencies {
    implementation(libs.atlas.countries)
    implementation(libs.atlas.currencies)
    implementation(libs.atlas.states)
}
```

Atlas targets Java 21: the service runs on Java 21 or later.

## One instance per process

Build the `Atlas` during startup, before the service accepts traffic, and register it as a
singleton in whatever wires the application (a DI container, Ktor's application module, a
`main` function). Handlers read the singleton.

```kotlin
fun main() {
    val atlas = Atlas {
        install(Countries)
        install(Currencies)
        install(States.forAllCountries())
        locales("de", "fr", "es")
    }
    embeddedServer(Netty, port = 8080) { routes(atlas) }.start(wait = true)
}
```

An `Atlas` is immutable once built; its catalogs build some orderings and groupings the first time
they are read, under synchronization, so concurrent requests can read it freely.

On the JVM the costs are small: the United States' 20,000 cities load in about 130 ms, every one
of the 150,000 cities in about 600 ms with about 70 MB of heap. A backend may install
`Cities.forAllCountries()` when it serves any country; size the heap for it.

## Serving clients

- Resolve the client's language once per request with
  `atlas.locales.fromAcceptLanguage(request.header("Accept-Language"))`, then read every name with
  that locale id. `null` means English.
- Return codes (`country.code.value`) beside display names, so clients can store and send codes.
- Search endpoints call the catalog's `search(query, limit)`; always pass a `limit`.
- Treat an unknown code as a client error: lookups return `null`, and `byCountry` on states or
  cities throws `IllegalArgumentException` for a country that was not installed.

## Images

Flag and logo URLs point at the hosted copy, `https://atlas-assets.voir.dev/<hash>`, unless the
backend hosts the files itself and sets `assetBaseUrl(...)`.
Hosting options, including serving the `atlas-assets` jar from the classpath:
[media.md](media.md).
