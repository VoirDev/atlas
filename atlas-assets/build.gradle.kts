// The image files themselves, for applications to host: a jar on Maven with the images on the
// classpath, and a zip for the GitHub Release with the folders at its root. Both carry flags/ and
// cryptos/ exactly as assets/ holds them, the paths atlas-media gives each file.

plugins {
    base
    id("atlas.publishing")
}

description = "Atlas assets: the flag and cryptocurrency image files atlas-media describes."

/** The image files, as committed. */
val assetFiles = copySpec {
    from(assetFiles())
}

val assetsJar by tasks.registering(Jar::class) {
    group = "build"
    description = "Packs the image files under dev/voir/atlas/assets/ for the Maven artifact."
    archiveBaseName.set(project.name)
    into("dev/voir/atlas/assets") { with(assetFiles) }
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

val assetsZip by tasks.registering(Zip::class) {
    group = "build"
    description = "Packs the image files with flags/ and cryptos/ at the root, for the GitHub Release."
    archiveBaseName.set(project.name)
    with(assetFiles)
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

val assetsHash by tasks.registering {
    group = "build"
    description = "Writes the hash of the image files, the folder they are hosted under, to build/assets-hash.txt."
    val root = rootProject.layout.projectDirectory.dir("assets").asFile
    val files = assetFiles()
    val output = layout.buildDirectory.file("assets-hash.txt")
    inputs.files(files).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(output)
    doLast { output.get().asFile.writeText(assetsHash(root, files) + "\n") }
}

// Lets other builds in this repository, such as the starter's tests, put the jar on a classpath.
configurations.consumable("assetsElements") {
    outgoing.artifact(assetsJar)
}

tasks.named("assemble") {
    dependsOn(assetsJar, assetsZip)
}

publishing {
    publications {
        create<MavenPublication>("assets") {
            artifactId = project.name
            artifact(assetsJar)
            pom { atlasDefaults(project) }
        }
    }
}
