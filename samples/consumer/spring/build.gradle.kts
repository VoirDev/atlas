// A Spring Boot application configured through atlas.* properties, serving the atlas-assets files.

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(atlas.spring.boot.starter)
    implementation(atlas.countries)
    implementation(atlas.currencies)
    implementation(atlas.states)
    implementation(atlas.media)
    runtimeOnly(atlas.assets)
    implementation(libs.spring.boot.starter.webmvc)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.kotlin.test)
}

tasks.test {
    useJUnitPlatform()
}
