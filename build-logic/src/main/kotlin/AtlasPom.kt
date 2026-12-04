import org.gradle.api.Project
import org.gradle.api.publish.maven.MavenPom

/**
 * Fills the POM every published Atlas artifact shares: name, description, license, developer and
 * source repository.
 *
 * @param project Project being published; its name and description go into the POM.
 */
fun MavenPom.atlasDefaults(project: Project) {
    name.set(project.name)
    description.set(project.description)
    inceptionYear.set("2026")
    url.set("https://github.com/VoirDev/atlas/")

    licenses {
        license {
            name.set("The Apache License, Version 2.0")
            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            distribution.set("repo")
        }
    }

    developers {
        developer {
            id.set("checksanity")
            name.set("Gary Bezruchko")
            email.set("hello@voir.dev")
            organization.set("VOIR")
            organizationUrl.set("https://voir.dev")
        }
    }

    scm {
        url.set("https://github.com/VoirDev/atlas/")
        connection.set("scm:git:git://github.com/VoirDev/atlas.git")
        developerConnection.set("scm:git:ssh://git@github.com/VoirDev/atlas.git")
    }
}
