plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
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

    // Navigation Component: knihovna pro přepínání mezi fragmenty
    // "fragment" část umí fragmenty zobrazovat v NavHostFragment
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.4")
    // "ui" část propojuje navigaci s prvky rozhraní (např. tlačítko Zpět)
    implementation("androidx.navigation:navigation-ui-ktx:2.8.4")
    // DataStore Preferences: ukládání jednoduchých dvojic klíč-hodnota
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    // lifecycleScope: korutiny navázané na životní cyklus fragmentu
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    // Room: databáze nad SQLite
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    // ksp(...) = tuhle knihovnu používá generátor při sestavení, do aplikace se nebalí
    ksp(libs.androidx.room.compiler)
    // RecyclerView: efektivní seznam (pravděpodobně už přijde s Material, ale je dobré ho mít explicitně)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}