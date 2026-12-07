import java.io.FileInputStream
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Kotlin is built into AGP 9; no separate org.jetbrains.kotlin.android plugin.
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Signing passwords and an optional default OpenRouter model come from local.properties (never
// committed). There is deliberately no OpenRouter key here: chat uses on-device Gemini Nano, and
// OpenRouter only with a key the user enters in Settings — so no API key ships inside the APK.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}
// Default model for users who enter their own OpenRouter key.
val openRouterModel: String =
    localProps.getProperty("OPENROUTER_MODEL", "google/gemma-4-26b-a4b-it:free")

android {
    namespace = "com.example.weatherly"
    // Compile against Android 17 (API 37.1), the minimum Compose BOM 2026.12 and current AndroidX
    // require. targetSdk stays 36: the app's runtime behaviour doesn't change until it's raised.
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "io.github.smenon2710.skyspeak"
        minSdk = 26
        targetSdk = 36
        versionCode = 17
        versionName = "1.0.16"

        // Surfaced to code via BuildConfig.OPENROUTER_MODEL.
        buildConfigField("String", "OPENROUTER_MODEL", "\"$openRouterModel\"")
    }

    // Release keystore lives at the project root (weatherly-release.jks), gitignored.
    // STORE_PASSWORD / KEY_PASSWORD come from local.properties — never committed.
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("weatherly-release.jks")
            storePassword = localProps.getProperty("STORE_PASSWORD")
            keyAlias = "weatherly"
            keyPassword = localProps.getProperty("KEY_PASSWORD")
        }
    }

    buildTypes {
        // Own app id for debug builds so they install alongside the Play Store copy on a test phone
        // instead of failing on its signing key (see CLAUDE.md "Test device vs. Production").
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            ndk {
                debugSymbolLevel = "FULL"
            }
            // AGP 9.3+ optimization DSL — enables both code optimization and optimized resource
            // shrinking. Confirmed via a real clean bundleRelease that this coexists fine
            // alongside the legacy isMinifyEnabled/isShrinkResources/proguardFiles lines above
            // (kept for now rather than migrating keep rules to src/release/keepRules/*.keep —
            // lower-risk, pure addition).
            optimization {
                enable = true
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // Compose (versions managed by the BOM)
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")

    // Direct pin, not a dependency this app uses directly (no Fragment usage anywhere, 100%
    // Compose): com.google.android.gms:play-services-base/-basement (transitives of
    // play-services-location below) pin androidx.fragment:fragment:1.1.0 internally regardless
    // of which play-services-location version is used — confirmed via
    // `gradle dependencyInsight --dependency androidx.fragment:fragment`. Forcing Gradle's
    // conflict resolution to a newer version here is what actually clears Play Console's
    // "outdated SDK version of androidx.fragment:fragment" vitals finding.
    implementation("androidx.fragment:fragment:1.9.1")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.moshi:moshi:1.15.2")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.2")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    // Unit tests
    testImplementation("junit:junit:4.13.2")

    // Location (FusedLocationProvider)
    implementation("com.google.android.gms:play-services-location:21.4.0")

    // Home-screen widget (Jetpack Glance)
    implementation("androidx.glance:glance-appwidget:1.2.0")

    // Background weather-alert notifications (see notifications/WeatherAlertWorker.kt) —
    // periodic work survives process death/reboot without a BOOT_COMPLETED receiver of our own.
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    // On-device Gemini Nano for AI chat, through ML Kit's Prompt API (data/repository/OnDeviceChat.kt).
    // beta5 and later are compiled with Kotlin 2.4+, so this needs the project's Kotlin at 2.4 or newer.
    implementation("com.google.mlkit:genai-prompt:1.0.0-beta5")
}
