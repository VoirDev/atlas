plugins {
    id("atlas.dataset")
}

description = "Atlas currencies: ISO 4217 currencies with localized names."

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
        }
    }
}
