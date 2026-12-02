plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.albertberbesi.kinetta"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.albertberbesi.kinetta"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"
    }

    // Llave fija: así cada APK nuevo se instala encima del anterior sin desinstalar.
    signingConfigs {
        create("fija") {
            storeFile = file("kinetta.jks")
            storePassword = "kinetta2026"
            keyAlias = "kinetta"
            keyPassword = "kinetta2026"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("fija")
        }
        release {
            isMinifyEnabled = false
            // Firma de prueba para poder instalar el APK directo (sin Play Store).
            // Para publicar en Play Store, crea tu propia llave en Build > Generate Signed Bundle / APK.
            signingConfig = signingConfigs.getByName("fija")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-ktx:1.9.1")
}
