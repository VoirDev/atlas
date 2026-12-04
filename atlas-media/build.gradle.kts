plugins {
    id("atlas.dataset")
}

description = "Atlas media: flags and the metadata of every image, with URLs under a configurable host."

// Generation checks that every image the data lists exists under assets/, so it reruns when they change.
tasks.named<JavaExec>("generateDataSources") {
    inputs.dir(rootProject.layout.projectDirectory.dir("assets")).withPathSensitivity(PathSensitivity.RELATIVE)
}
