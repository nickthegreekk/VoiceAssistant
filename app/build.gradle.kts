plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.nikosm.voiceassistant"
    compileSdk {
        version = release(37)
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    defaultConfig {
        applicationId = "com.nikosm.voiceassistant"
        minSdk = 31
        targetSdk = 37
        versionCode = 11
        versionName = "1.0.11"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        externalNativeBuild {
            cmake {
                cppFlags += ""
                arguments += "-DANDROID_STL=c++_shared"
            }
        }
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // S4: BuildConfig.DEBUG gates conversation-content logging
    }
    // JVM unit tests (SettingsManagerCorruptionTest) exercise the real SettingsManager,
    // whose init-recovery and JSON-corruption guards call android.util.Log, and whose
    // encrypted-prefs branch needs AndroidKeyStore to be unavailable so the constructor
    // falls back to plaintext prefs. Stubbed framework calls must return defaults
    // instead of throwing "not mocked".
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.security.crypto)
    implementation(libs.kotlinx.serialization.json)
    implementation("com.squareup.okhttp3:okhttp:5.5.0")
    // Spontaneous-message scheduling (step 5). Deliberately NOT used for exact timing —
    // WorkManager batches and defers for battery, which the persona editor states out loud.
    // Chosen over AlarmManager chiefly because it reschedules itself across reboots and
    // this app has no boot receiver.
    implementation(libs.androidx.work.runtime.ktx)
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.19.2")
    testImplementation(libs.junit)
    // Real org.json for JVM tests: the android.jar stub's JSONObject returns default
    // values under returnDefaultValues, which would make importLegacyBackup's parsing
    // untestable (has() always false). The real artifact shadows it on the test
    // classpath only. 20260719 fixes CVE-2026-59171 (JSONTokener unbounded numeric string);
    // the Linux port carries the same version at runtime.
    testImplementation("org.json:json:20260719")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Lets an instrumented test drive SpontaneousDeliveryWorker directly (TestWorkerBuilder)
    // and inspect the unique-work chain it leaves behind, without waiting out a real delay.
    androidTestImplementation(libs.androidx.work.testing)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Custom persona artwork (icon + background). Coil 3 core handles java.io.File
    // models natively — the persona images live in our own filesDir, so no
    // network artifact is required.
    implementation(libs.coil.compose)
}