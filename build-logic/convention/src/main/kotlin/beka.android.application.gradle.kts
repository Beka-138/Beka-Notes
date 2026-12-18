plugins {
    id("com.android.application")
}

android {
    compileSdk = buildPropertyInt("COMPILE_SDK")
    defaultConfig {
        applicationId = "com.beka.notes"
        minSdk = buildPropertyInt("MIN_SDK")
        targetSdk = buildPropertyInt("TARGET_SDK")
        versionCode = buildPropertyInt("VERSION_CODE")
        versionName = buildProperty("VERSION_NAME")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation(bekalibs.findBundle("unitTests").get())
}
