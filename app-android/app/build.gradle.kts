plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP: transforma las anotaciones de Room (@Entity, @Dao, @Query...) en código Kotlin
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.aleyleo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.aleyleo"
        // Se puede instalar desde Android 8.0
        minSdk = 26
        // 36: en Android 17 (targetSdk 37) el acceso a la red local (10.0.2.2) se bloquea
        // si no se pide el permiso ACCESS_LOCAL_NETWORK. Con 36 basta el permiso INTERNET.
        targetSdk = 36
        versionCode = 3
        versionName = "3.0"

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
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)                     // Material Design 3
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)           // viewModel() en las pantallas (MVVM)
    implementation(libs.androidx.navigation.compose)                    // Navegación entre pantallas

    // Base de datos local Room 3
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)

    // collectAsStateWithLifecycle (usado en la pantalla del QR)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Lector de códigos QR de Google (abre la cámara y devuelve el texto del código)
    implementation(libs.google.code.scanner)
    implementation("androidx.compose.material:material-icons-extended")

    // Dibuja el QR de cada producto en "Editar producto" (propietaria)
    implementation(libs.zxing.core)

    // Muestra las fotos elegidas desde la galería
    implementation(libs.coil.compose)

    // Retrofit: llamadas HTTP al backend + Gson para convertir JSON <-> data class
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)          // Para agregar el token JWT a cada petición

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
