plugins {
    alias(libs.plugins.beka.android.library.compose)
}

android {
    namespace = "com.beka.notes.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.tea)
    implementation(libs.androidx.lifecycle.runtime.ktx)
}
