// Setup for a dataset module: an atlas-core dependency, the module's wire classes, and the encoded
// data generated from data/ at build time. The dataset name is the module name without "atlas-".

plugins {
    id("atlas.kmp-library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    compilerOptions {
        optIn.addAll(
            "dev.voir.atlas.AtlasInternalApi",
            "kotlinx.serialization.ExperimentalSerializationApi",
        )
    }

    sourceSets {
        commonMain {
            // Wire classes are also compiled into :data-tools, which encodes the data with them.
            kotlin.srcDir("src/wire/kotlin")
            dependencies {
                api(project(":atlas-core"))
                implementation(libs.findLibrary("kotlinx-serialization-protobuf").get())
            }
        }
    }
}

generateDataSources(project.name.removePrefix("atlas-"))
