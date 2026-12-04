@file:OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)

import com.vanniktech.maven.publish.MavenPublishBaseExtension

// Shared setup for a published JVM-only Atlas module, such as the Spring Boot starter: explicit
// API, ABI dumps, JUnit Platform tests, and publication through atlas.publishing.

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("com.vanniktech.maven.publish")
    id("atlas.publishing")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    abiValidation()
    explicitApi()
    jvmToolchain(21)
}

dependencies {
    "testImplementation"(libs.findLibrary("kotlin-test").get())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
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
