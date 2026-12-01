plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mustafa.telsiz"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.mustafa.telsiz"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    androidResources { noCompress.addAll(listOf("mp3", "ogg")) }
}

dependencies {
    implementation("androidx.core:core:1.13.1")
}
