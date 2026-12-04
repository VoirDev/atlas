# Setup

## Repository

Atlas is published to GitHub Packages, not Maven Central. Add its repository to
`settings.gradle.kts`, limited to the Atlas group so no other dependency resolves from it:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository {
                maven("https://maven.pkg.github.com/VoirDev/atlas") {
                    name = "Atlas"
                    credentials(PasswordCredentials::class)
                }
            }
            filter { includeGroup("dev.voir.atlas") }
        }
    }
}
```

GitHub Packages asks for credentials even for public packages. `credentials(PasswordCredentials::class)`
with the repository name `Atlas` reads the Gradle properties `AtlasUsername` (a GitHub user name)
and `AtlasPassword` (a classic personal access token with `read:packages`). Set them in
`~/.gradle/gradle.properties`, or on CI as the environment variables
`ORG_GRADLE_PROJECT_AtlasUsername` and `ORG_GRADLE_PROJECT_AtlasPassword`. Never commit them.

## Versions

Every Atlas artifact is released together at one version. Keep that version in one place, such as
a version catalog, and use it for every `dev.voir.atlas` dependency:

```toml
[versions]
atlas = "0.1.0"

[libraries]
atlas-countries = { module = "dev.voir.atlas:atlas-countries", version.ref = "atlas" }
atlas-currencies = { module = "dev.voir.atlas:atlas-currencies", version.ref = "atlas" }
```

Mixing versions of Atlas artifacts is unsupported: datasets are encoded for the `atlas-core` of
their own release. Before 1.0, any minor release may change the API; read the `CHANGELOG.md` of
the release before upgrading.

`atlas-core` comes with every dataset artifact; depend on it directly only when code uses `Atlas`
without reading any dataset type.

## Building against a local Atlas

To try unreleased Atlas changes, publish them from a checkout of the Atlas repository:

```bash
./gradlew publishToMavenLocal
```

This installs every artifact at the version in its `VERSION` file into `~/.m2/repository`. In the
application, add Maven Local limited to the Atlas group, ahead of the GitHub Packages entry:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenLocal { content { includeGroup("dev.voir.atlas") } }
        // ...
    }
}
```

Maven Local is for local development only: remove it before the change is merged, and depend on a
released version.

## Requirements

| Platform | Requirement |
| --- | --- |
| JVM | Java 21 or later |
| Android | `minSdk` 23 or later |
| iOS | `iosArm64`, `iosSimulatorArm64` |
| JS, Wasm | `js` and `wasmJs`, browser and Node.js |
| Spring Boot | 4.2 or later, Java 21 or later |

Atlas is built with Kotlin 2.4. A Kotlin Multiplatform application compiles against it with the
same Kotlin version or a later one.
