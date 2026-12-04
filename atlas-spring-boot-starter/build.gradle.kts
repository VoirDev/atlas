plugins {
    id("atlas.jvm-library")
}

description = "Atlas Spring Boot starter: an Atlas bean configured from atlas.* properties."

/** Dataset modules the starter can install. An application depends on the ones it lists. */
val datasetModules = listOf(
    ":atlas-currencies",
    ":atlas-countries",
    ":atlas-states",
    ":atlas-cities",
    ":atlas-regions",
    ":atlas-languages",
    ":atlas-timezones",
    ":atlas-central-banks",
    ":atlas-cryptos",
    ":atlas-media",
)

dependencies {
    api(project(":atlas-core"))

    // Provided by the application: its Spring Boot version and the dataset modules it chose.
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.boot.starter.webmvc)
    datasetModules.forEach { compileOnly(project(it)) }

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc)
    datasetModules.forEach { testImplementation(project(it)) }
    testRuntimeOnly(project(":atlas-assets", "assetsElements"))
}
