@file:OptIn(
    org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class,
    org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class,
)

import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.EnvSpec

// Shared setup for every published Atlas module: all Kotlin Multiplatform targets, explicit API,
// ABI dumps, and publication through atlas.publishing.

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("com.vanniktech.maven.publish")
    id("atlas.publishing")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    abiValidation()
    explicitApi()
    jvmToolchain(21)

    android {
        namespace = "dev.voir." + project.name.replace('-', '.')
        compileSdk = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
        minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
        withHostTest {}
    }

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    // Tests load the real bundled data, which on Node.js can outlast mocha's 2 s default when the
    // whole build runs in parallel. Kotlin/Native and browser tests have no per-test limit.
    js {
        browser()
        nodejs {
            testTask { useMocha { timeout = "10s" } }
        }
    }

    wasmJs {
        browser()
        nodejs {
            testTask { useMocha { timeout = "10s" } }
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.findLibrary("kotlin-test").get())
        }
    }
}

// Node.js, Yarn and Binaryen resolve from the repositories declared in settings.gradle.kts, so the
// Kotlin plugin must not add its own. Their setup tasks live on this project and the root project.
setOf(project, rootProject).forEach { target ->
    target.plugins.configureEach {
        target.extensions.extensionsSchema
            .filter { EnvSpec::class.java.isAssignableFrom(it.publicType.concreteClass) }
            .forEach { (target.extensions.getByName(it.name) as EnvSpec<*>).downloadBaseUrl.set(null as String?) }
    }
}

tasks.named("check") {
    dependsOn("checkKotlinAbi")
}

extensions.configure<MavenPublishBaseExtension> {
    coordinates(
        groupId = project.group.toString(),
        artifactId = project.name,
        version = project.version.toString(),
    )

    pom { atlasDefaults(project) }
}
