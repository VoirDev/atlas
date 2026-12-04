// Where every Atlas artifact is published: GitHub Packages, and a local staging repository under
// the root build directory that a consumer build can resolve from.

plugins {
    `maven-publish`
}

extensions.configure<PublishingExtension> {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/VoirDev/atlas")
            credentials {
                username = providers.environmentVariable("GITHUB_ACTOR").orNull
                password = providers.environmentVariable("GITHUB_TOKEN").orNull
            }
        }
        maven {
            name = "localRelease"
            url = rootProject.layout.buildDirectory.dir("local-maven").get().asFile.toURI()
        }
    }
}
