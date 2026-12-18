plugins {
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.beka.android.feature)
}

android {
    namespace = "com.beka.notes.settings"
    buildFeatures { buildConfig = true }
    defaultConfig {
        buildConfigField("String", "APP_VERSION", "\"${buildProperty("VERSION_NAME")}\"")
        buildConfigField("int", "APP_BUILD", buildPropertyInt("VERSION_CODE").toString())
    }
}

dependencies {
    androidTestImplementation(libs.androidx.espresso.core)
}
