plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.paketsoftware.infcats"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.paketsoftware.infcats"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            isShrinkResources = true;
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

}