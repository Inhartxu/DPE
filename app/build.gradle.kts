plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// Versión de la app. Súbela en cada release (vX.Y.Z en Git).
val appVersionCode = 43
val appVersionName = "3.13"

android {
    namespace = "com.inhartxu.dpe"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.inhartxu.dpe"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    // La firma se configura en CI con secretos de GitHub (nunca en el repositorio).
    signingConfigs {
        create("release") {
            val ksPath = System.getenv("DPE_KEYSTORE_PATH")
            if (ksPath != null) {
                storeFile = file(ksPath)
                storePassword = System.getenv("DPE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("DPE_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "dpe"
                keyPassword = System.getenv("DPE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("com.google.zxing:core:3.5.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Cámara (CameraX)
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")

    // OCR en el propio móvil (ML Kit, sin conexión)
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // Guardado cifrado de la clave de API
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Peticiones a la API de Gemini
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
