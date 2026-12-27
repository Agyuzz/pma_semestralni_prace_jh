plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.vanocni_aplikace"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.vanocni_aplikace"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Navigation Compose: knihovna pro přepínání mezi obrazovkami v aplikaci
    implementation("androidx.navigation:navigation-compose:2.8.4")
}