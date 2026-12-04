// A separate build that uses Atlas the way an application does: it resolves dev.voir.atlas only
// from the publications staged in ../../build/local-maven, never from the projects of this
// repository. ci/verify stages them and runs it; see docs/releasing.md.

rootProject.name = "atlas-consumer"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

/** The repository root, which holds VERSION and the staged publications. */
val repositoryRoot: File = settingsDir.resolve("../..").canonicalFile

dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository {
                maven {
                    name = "stagedAtlas"
                    url = repositoryRoot.resolve("build/local-maven").toURI()
                }
            }
            filter { includeGroup("dev.voir.atlas") }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            from(files(repositoryRoot.resolve("gradle/libs.versions.toml")))
        }
        // The Atlas artifacts at the version the repository stages.
        create("atlas") {
            version(
                "atlas",
                providers.gradleProperty("releaseVersion").orNull
                    ?: repositoryRoot.resolve("VERSION").readText().trim(),
            )
            listOf(
                "core", "currencies", "countries", "states", "cities", "regions", "languages",
                "timezones", "central-banks", "cryptos", "media", "assets", "spring-boot-starter",
            ).forEach { library(it, "dev.voir.atlas", "atlas-$it").versionRef("atlas") }
        }
    }
}

include(":jvm")
include(":spring")
include(":multiplatform")
include(":opt-in-check")
