plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "r3tr0boidx.postleitzaehler"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "r3tr0boidx.postleitzaehler"
        minSdk = 30
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The key lives outside the repo, see README.md. Without it, release builds come out unsigned.
    val storePassword = providers.gradleProperty("postleitzaehlerStorePassword").orNull
    if (storePassword != null) signingConfigs.create("release") {
        storeFile = file(System.getProperty("user.home") + "/.android/postleitzaehler.jks")
        this.storePassword = storePassword
        keyAlias = "release"
        keyPassword = storePassword
    }

    buildTypes.named("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        signingConfig = signingConfigs.findByName("release")
    }

    // Also keeps the libraries' own texts from showing up in a language the app doesn't have.
    androidResources { localeFilters += listOf("en", "de") }

    // Encrypted list of dependencies that only Google can read. F-Droid rejects APKs that contain it.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.1")

    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}
