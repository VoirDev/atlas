// Build-time program that validates data/ and generates the encoded data compiled into the
// published modules. It is not published.

plugins {
    id("atlas.jvm-tool")
}

kotlin {
    compilerOptions {
        optIn.add("kotlinx.serialization.ExperimentalSerializationApi")
    }

    // Each dataset's wire classes, so data is encoded with exactly the classes that decode it.
    sourceSets.main {
        rootDir.listFiles().orEmpty()
            .map { it.resolve("src/wire/kotlin") }
            .filter { it.isDirectory }
            .forEach { kotlin.srcDir(it) }
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.serialization.protobuf)
    testImplementation(libs.kotlin.test)
}
