// Code that touches an @AtlasInternalApi declaration without opting in. Its compilation must fail:
// ci/verify runs it and expects the opt-in error. It is not part of the consumer's checks.

plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(atlas.core)
}
