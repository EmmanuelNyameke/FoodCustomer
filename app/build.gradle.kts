plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {

    namespace = "com.app.foodcustomer"

    compileSdk = 37

    defaultConfig {

        applicationId = "com.app.customer"

        minSdk = 24

        targetSdk = 36

        versionCode = 1

        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            optimization {
                enable = false
            }
        }
    }

    compileOptions {

        // Java 17 is required for the current
        // Android/Compose/Hilt setup.
        sourceCompatibility = JavaVersion.VERSION_17

        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {

        compose = true
    }
}

dependencies {

    // =========================================================
    // COMPOSE
    // =========================================================

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime)

    implementation(libs.androidx.compose.ui)

    implementation(libs.androidx.compose.ui.graphics)

    implementation(libs.androidx.compose.ui.tooling.preview)

    // Provides additional Material icons such as Visibility and VisibilityOff.
    implementation(libs.androidx.compose.material.icons.extended)


    // =========================================================
    // ANDROID CORE
    // =========================================================

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)


    // =========================================================
    // NAVIGATION
    // =========================================================

    implementation(libs.androidx.navigation.compose)


    // =========================================================
    // HILT
    // =========================================================

    // Provides Hilt dependency injection.
    implementation(libs.hilt.android)

    // Provides Hilt integration with Compose ViewModels.
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // Generates Hilt dependency-injection code.
    ksp(libs.hilt.android.compiler)

    // =========================================================
    // ROOM
    // =========================================================

    implementation(libs.androidx.room.runtime)

    implementation(libs.androidx.room.ktx)

    ksp(libs.androidx.room.compiler)


    // =========================================================
    // RETROFIT
    // =========================================================

    implementation(libs.retrofit)

    implementation(libs.retrofit.converter.gson)


    // =========================================================
    // OKHTTP
    // =========================================================

    implementation(libs.okhttp)

    implementation(libs.okhttp.logging.interceptor)


    // =========================================================
    // DATASTORE
    // =========================================================

    implementation(libs.androidx.datastore.preferences)


    // =========================================================
    // WORKMANAGER
    // =========================================================

    implementation(libs.androidx.work.runtime.ktx)

    // Coil
    implementation(libs.coil.compose)


    // =========================================================
    // UNIT TESTING
    // =========================================================

    testImplementation(libs.junit)


    // =========================================================
    // ANDROID TESTING
    // =========================================================

    androidTestImplementation(platform(libs.androidx.compose.bom))

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(libs.androidx.junit)


    // =========================================================
    // DEBUG
    // =========================================================

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    debugImplementation(libs.androidx.compose.ui.tooling)
}