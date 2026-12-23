buildscript {
    dependencies {
        // AGP'nin yerleşik Kotlin sürümü yerine güncel kararlı sürüm.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:${libs.versions.kotlin.get()}")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
