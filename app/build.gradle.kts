plugins {
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.beka.android.application.compose)
}

android {
    namespace = "com.beka.notes"
}

dependencies {
    implementation(projects.features.notes)
    implementation(projects.features.editor)
    implementation(projects.features.settings)
    implementation(projects.designSystem)
    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.presentation)

    implementation(libs.bundles.navigation)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
