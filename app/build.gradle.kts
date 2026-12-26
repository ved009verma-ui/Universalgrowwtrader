plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.universalgrowwtrader"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.universalgrowwtrader"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"
    }
}
