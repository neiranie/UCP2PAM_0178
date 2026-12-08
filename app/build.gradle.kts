// FILE: app/build.gradle.kts
// FUNGSI: Pengaturan modul aplikasi: versi Android, fitur Compose, dan daftar library yang dipakai.

// ===== BAGIAN: Plugin =====
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// ===== BAGIAN: Pengaturan Android =====
android {
    namespace = "com.example.ucp2pam_0178"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ucp2pam_0178"
        minSdk = 24
        // [ERROR] Tetap 36: aplikasi yang menargetkan Android 17 (API 37) diblokir
        // mengakses jaringan lokal (termasuk 10.0.2.2) tanpa izin ACCESS_LOCAL_NETWORK,
        // sehingga permintaan ke backend selalu timeout
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    }
}

// ===== BAGIAN: Library =====
dependencies {
    // Bawaan project (Compose + Material 3)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // MVVM: ViewModel dan collectAsStateWithLifecycle
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Navigation Compose
    implementation(libs.androidx.navigation.compose)

    // Retrofit, Gson, dan OkHttp (untuk Interceptor)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)

    // [AUTH] DataStore untuk menyimpan token
    implementation(libs.androidx.datastore.preferences)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Bawaan project (testing)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}