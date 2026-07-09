plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services") // ✅ Correcto, levanta el nuevo json
}

android {
    namespace = "com.example.migloboapp"
    compileSdk = 36 // Simplificado para evitar errores de sintaxis en el release block

    defaultConfig {
        applicationId = "com.example.migloboapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation("com.google.android.gms:play-services-location:21.1.0")
    implementation(libs.google.maps)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // 🖼️ Para mostrar las fotos que los usuarios peguen mediante links
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // 🔥 BASE DE DATOS DE TEXTO (100% Gratuita para tus fiestas)
    implementation("com.google.firebase:firebase-database-ktx:20.3.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}