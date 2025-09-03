plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.swap.mutebd"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.swap.mutebd"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
        
        // MapLibre Access Token
        buildConfigField("String", "MAPLIBRE_ACCESS_TOKEN", "\"${project.findProperty("MAPLIBRE_ACCESS_TOKEN") ?: ""}\"")
    }

    buildFeatures {
        compose = true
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
    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation(libs.androidx.material3)
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Firebase (BOM) and services
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")

    // Play Services (Location for Fused + Geofencing)
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // MapLibre (Open-source maps) - using Mapbox coordinates
    implementation("com.mapbox.mapboxsdk:mapbox-android-sdk:9.6.2")

    // Room (local cache) — compiler will be added later when entities are defined
    implementation("androidx.room:room-ktx:2.6.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // DataStore for local preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")
}

// Enable KSP for Room if using KSP; fall back to KAPT if needed
// plugins { id("com.google.devtools.ksp") version "1.0.0" }
