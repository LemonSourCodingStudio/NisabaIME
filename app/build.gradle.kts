plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.nisaba.ime"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.nisaba.ime"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
