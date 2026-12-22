plugins {
    id("com.android.application")
}

android {
    namespace = "com.tiles.overlay.systemui"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tiles.overlay.systemui"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-wp81"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}
