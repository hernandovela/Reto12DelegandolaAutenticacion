plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// A fresh clone can build and show the setup message before Firebase is configured.
if (file("google-services.json").isFile) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "co.edu.ucc.reto12.auth"
    compileSdk = 36

    defaultConfig {
        applicationId = "co.edu.ucc.reto12.auth"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.browser:browser:1.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.9.2")
    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))
    implementation("com.google.firebase:firebase-auth")
}
