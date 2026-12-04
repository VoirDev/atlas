// A plain JVM application that installs datasets and reads them.

plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(atlas.countries)
    implementation(atlas.currencies)
    implementation(atlas.states)
    implementation(atlas.cities)
    implementation(atlas.regions)
    implementation(atlas.languages)
    implementation(atlas.timezones)
    implementation(atlas.central.banks)
    implementation(atlas.cryptos)
    implementation(atlas.media)

    testImplementation(libs.kotlin.test)
}

tasks.test {
    useJUnitPlatform()
}
