// Top-level build file — AGP 9.5 with built-in Kotlin
plugins {
    id("com.android.application") version "9.5.0" apply false
    // org.jetbrains.kotlin.android is NOT needed with AGP 9+ (built-in Kotlin)
    id("com.google.devtools.ksp") version "2.2.10-2.0.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
