import org.gradle.api.Project
import org.gradle.api.attributes.Usage
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.PathSensitivity
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Generates this module's Kotlin source from the JSON under the root `data/` directory.
 *
 * The `:data-tools` program validates the data and writes the generated files, which are compiled
 * into `commonMain`. Nothing generated is committed: `data/` stays the only source of truth.
 *
 * @param target What to generate, as `:data-tools` names it: `core` or a dataset name.
 */
fun Project.generateDataSources(target: String) {
    val generator = configurations.create("atlasDataGenerator") {
        isCanBeConsumed = false
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        }
    }
    dependencies.add(generator.name, dependencies.project(mapOf("path" to ":data-tools")))

    val dataDir = rootProject.layout.projectDirectory.dir("data")
    val outputDir = layout.buildDirectory.dir("generated/atlas-data/commonMain/kotlin")

    val generate = tasks.register<JavaExec>("generateDataSources") {
        group = "build"
        description = "Validates data/ and generates the Kotlin source holding the encoded $target data."
        classpath = generator
        mainClass.set("dev.voir.atlas.tools.MainKt")
        inputs.dir(dataDir).withPathSensitivity(PathSensitivity.RELATIVE)
        outputs.dir(outputDir)
        args(target, dataDir.asFile.absolutePath, outputDir.get().asFile.absolutePath)
    }

    extensions.configure(KotlinMultiplatformExtension::class.java) {
        sourceSets.named("commonMain") {
            kotlin.srcDir(generate)
        }
    }
}
