// Top-level build file where you can add configuration options common to all sub-projects/modules.

// AGP 9 uses its built-in Kotlin (KGP 2.2.x) unless a newer KGP is put on the build classpath.
// We need Kotlin 2.3+ (see `kotlin` in libs.versions.toml); keep compose/serialization plugins on the same version.
buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
}