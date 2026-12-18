plugins {
    alias(libs.plugins.beka.android.library.compose)
}

android {
    namespace = "com.beka.notes.designsystem"
}

dependencies {
    implementation(projects.core.domain)
}
