plugins {
    base
}

val projectVersion = providers.gradleProperty("releaseVersion")
    .orElse(providers.fileContents(layout.projectDirectory.file("VERSION")).asText.map { it.trim() })
    .get()

allprojects {
    group = "dev.voir.atlas"
    version = projectVersion
}
