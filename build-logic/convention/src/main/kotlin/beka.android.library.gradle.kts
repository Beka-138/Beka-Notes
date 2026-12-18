plugins {
    id("com.android.library")
}

android {
    compileSdk = buildPropertyInt("COMPILE_SDK")
    defaultConfig {
        minSdk = buildPropertyInt("MIN_SDK")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation(bekalibs.findBundle("unitTests").get())
}
