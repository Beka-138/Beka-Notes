plugins {
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.beka.android.feature)
}

android {
    namespace = "com.beka.notes.notes"
}

dependencies {
    androidTestImplementation(libs.androidx.espresso.core)
}
