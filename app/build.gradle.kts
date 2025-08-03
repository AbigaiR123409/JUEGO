plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.juego"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.juego"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Dependencias básicas de Wear OS
    implementation(libs.play.services.wearable)
    implementation(libs.core.splashscreen)

    // Dependencias de Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.ui)
    implementation(libs.ui.graphics)
    implementation(libs.ui.tooling.preview)
    implementation(libs.compose.material)
    implementation(libs.compose.material3) // <--- AÑADE ESTA
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)

    // Dependencias específicas de Wear Compose
    implementation(libs.wear.compose.material)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.compose.navigation)

    // Dependencias para testing
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.ui.test.junit4)
    debugImplementation(libs.ui.tooling)
    debugImplementation(libs.ui.test.manifest)

    // Dependencias adicionales para el rompecabezas
    implementation(libs.coil.compose) // Para manejo de imágenes
    implementation(libs.accompanist.permissions) // Si necesitas permisos
    implementation(libs.kotlinx.coroutines.android) // Para operaciones asíncronas
}