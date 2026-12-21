plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.sameja.assistant"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.sameja.assistant"
        minSdk = 26
        targetSdk = 32
        versionCode = 1
        versionName = "0.1"
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
}
