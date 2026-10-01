// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.13.2" apply false
    // 1. Lock Kotlin to 2.0.0
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false

    // 2. Lock KSP to match Kotlin 2.0.0
    id("com.google.devtools.ksp") version "2.0.0-1.0.21" apply false

    // 3. Keep Hilt at 2.52
    id("com.google.dagger.hilt.android") version "2.52" apply false
}