plugins {
id("com.android.application")
id("org.jetbrains.kotlin.android")
}

android {
namespace = "com.ayahstudio.app"
compileSdk = 35

defaultConfig {
    applicationId = "com.ayahstudio.app"
    minSdk = 23
    targetSdk = 35
    versionCode = 1
    versionName = "0.1.0"
}

buildTypes {
    release {
        isMinifyEnabled = false
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}

buildFeatures {
    viewBinding = true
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
implementation("androidx.core:core-ktx:1.15.0")
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("com.google.android.material:material:1.12.0")
implementation("androidx.activity:activity-ktx:1.10.0")
implementation("androidx.constraintlayout:constraintlayout:2.2.0")

// مشغل التلاوات الصوتية
implementation("androidx.media3:media3-exoplayer:1.5.1")

// محرك معالجة وتصدير الفيديو
implementation("androidx.media3:media3-transformer:1.5.1")

}
