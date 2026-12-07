// Top-level build file. Versions are declared here and applied per-module.
plugins {
    id("com.android.application") version "9.5.3" apply false
    // Not applied anywhere (Kotlin is built into AGP 9); declared only to pin the Kotlin version
    // AGP's built-in Kotlin uses, which would otherwise be the older one AGP bundles.
    id("org.jetbrains.kotlin.android") version "2.5.0" apply false
    // Compose compiler is bundled with Kotlin 2.0+; this plugin enables it.
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
