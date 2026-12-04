@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

// A Kotlin Multiplatform module that compiles shared code against every published target. The iOS
// simulator framework links only on macOS.

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlinMultiplatformLibrary)
}

kotlin {
    jvmToolchain(21)

    android {
        namespace = "dev.voir.atlas.consumer"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    jvm()
    iosArm64()
    iosSimulatorArm64 {
        binaries.framework { baseName = "AtlasConsumer" }
    }
    js { browser() }
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            implementation(atlas.countries)
            implementation(atlas.currencies)
            implementation(atlas.cities)
            implementation(atlas.media)
        }
    }
}
