plugins {
    id("beka.android.library.compose")
}

dependencies {
    implementation(bekalibs.findBundle("navigation").get())
    implementation(bekalibs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
    implementation(bekalibs.findLibrary("kotlinx-coroutines-core").get())

    implementation(bekalibs.findLibrary("hilt-android").get())
    implementation(bekalibs.findLibrary("hilt-viewmodel-compose").get())
    add("ksp", bekalibs.findLibrary("hilt-compiler").get())

    implementation(project(":core:domain"))
    implementation(project(":core:presentation"))
    implementation(project(":core:tea"))
    implementation(project(":design-system"))
}
