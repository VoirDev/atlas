plugins {
    id("atlas.kmp-library")
}

description = "Atlas core: dataset installation, lookups, and localized search."

kotlin {
    compilerOptions {
        // The module declares AtlasInternalApi and uses it throughout its own code.
        optIn.add("dev.voir.atlas.AtlasInternalApi")
    }
}

generateDataSources("core")

/**
 * Writes the hash of the published image files into the library. Image URLs default to the hosted
 * folder of that hash, which changes only when an image does.
 */
val generateAssetsHash by tasks.registering {
    group = "build"
    description = "Generates the Kotlin constant holding the hash of the published image files."
    val root = rootProject.layout.projectDirectory.dir("assets").asFile
    val files = assetFiles()
    val outputDir = layout.buildDirectory.dir("generated/atlas-assets-hash/commonMain/kotlin")
    inputs.files(files).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get().file("dev/voir/atlas/AssetsHash.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package dev.voir.atlas
            |
            |/** Hash of the image files this release publishes; their hosted folder is named after it. */
            |internal const val ASSETS_HASH: String = "${assetsHash(root, files)}"
            |""".trimMargin(),
        )
    }
}

kotlin.sourceSets.named("commonMain") {
    kotlin.srcDir(generateAssetsHash)
}
