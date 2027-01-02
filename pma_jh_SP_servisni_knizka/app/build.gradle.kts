plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp) // zapne generování kódu v aplikaci
    alias(libs.plugins.navigation.safeargs) // generuje třídy *Directions z nav_graph

}

android {
    namespace = "com.example.pma_jh_sp_servisni_knizka"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.pma_jh_sp_servisni_knizka"
        minSdk = 26 // Android 8.0, díky tomu půjde používat java.time.LocalDate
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

    buildFeatures{
        viewBinding = true // ke každému XML layoutu se vygeneruje třída *Binding
    }
}

// Samostatný blok, patří MIMO android { }
ksp {
    // Sem Room uloží popis struktury databáze (hodí se při změnách tabulek)
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    //navigace
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler) // ksp místo implementation = jen při překladu
    //viewModel
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.fragment)
    implementation(libs.coil)
}