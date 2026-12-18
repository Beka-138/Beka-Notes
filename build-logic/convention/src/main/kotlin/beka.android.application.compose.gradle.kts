plugins {
    id("beka.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures.compose = true
}

androidComponents.configureComposePreview()

dependencies {
    val bom = bekalibs.findLibrary("androidx-compose-bom").get()
    implementation(platform(bom))
    androidTestImplementation(platform(bom))
    implementation(bekalibs.findBundle("compose").get())

    debugImplementation(bekalibs.findLibrary("androidx-compose-ui-tooling").get())
    debugImplementation(bekalibs.findLibrary("androidx-compose-ui-test-manifest").get())
    androidTestImplementation(bekalibs.findLibrary("androidx-compose-ui-test-junit4").get())
}
