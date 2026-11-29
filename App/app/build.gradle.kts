import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Lee app/google-services.json para que Firebase Cloud Messaging (recordatorios) sepa a qué proyecto pertenece.
    alias(libs.plugins.google.services)
}

// Direccion del backend. Por defecto sirve para el EMULADOR (10.0.2.2 = tu PC).
// En un celular fisico, agrega en local.properties (no se sube a Git):
//     backend.url=http://IP_DE_TU_PC:8081
val backendUrl: String = providers
    .fileContents(layout.projectDirectory.file("../local.properties"))
    .asText
    .orElse("")
    .map { texto: String ->
        Properties().apply { load(texto.reader()) }.getProperty("backend.url") ?: ""
    }
    .get()
    .trim()
    .trimEnd('/')
    .ifEmpty { "http://10.0.2.2:8081" }

// Huellas SHA-1 registradas para Google en app/google-services.json. La app compara la suya con estas para
// explicar por qué falla «Continuar con Google» (celular sin cuenta o app compilada en una PC no registrada).
val huellasGoogle: String = file("google-services.json").takeIf { it.exists() }?.readText()
    ?.let { texto ->
        Regex("\"certificate_hash\"\\s*:\\s*\"([0-9a-fA-F]{40})\"").findAll(texto)
            .map { it.groupValues[1].lowercase() }.distinct().joinToString(",")
    }
    .orEmpty()

android {
    namespace = "com.tecsup.tcweek"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.tecsup.tcweek"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "BACKEND_URL", "\"$backendUrl\"")
        buildConfigField("String", "HUELLAS_GOOGLE", "\"$huellasGoogle\"")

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
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    // MVVM, navegación e iconos
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.compose.material:material-icons-extended")

    // Recordatorios de actividades: el backend los envía con Firebase Cloud Messaging
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-messaging")

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Pruebas
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303") // solo pruebas: en JVM, org.json de Android viene vacío
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}