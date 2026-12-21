plugins {
    id("com.android.application")
}

android {
    namespace = "com.tiles.overlay.framework"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tiles.overlay.framework"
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
