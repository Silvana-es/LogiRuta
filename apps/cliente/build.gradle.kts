import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// URL publica de la politica de privacidad (se configura en gradle.properties)
val politicaUrl = providers.gradleProperty("logiruta.politicaUrl")
    .getOrElse("https://TU-USUARIO.github.io/LogiRuta/politica-privacidad")

android {
    namespace = "mx.logiruta.cliente"
    compileSdk = 36

    defaultConfig {
        applicationId = "mx.logiruta.cliente"
        minSdk = 26
        targetSdk = 36
        // El numero de compilacion lo inyecta el CI (BUILD_NUMBER); en local vale 1.
        versionCode = (System.getenv("BUILD_NUMBER") ?: "1").toInt()
        versionName = "1.0.0"
        buildConfigField("String", "URL_POLITICA", "\"$politicaUrl\"")
    }

    // La llave de carga se lee de variables de entorno (secretos de GitHub);
    // no existe en el repositorio. Sin variables, el release queda sin firmar.
    val keystorePath = System.getenv("KEYSTORE_PATH")
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    lint {
        // Los reportes quedan en build/reports/lint; el CI no falla por avisos de estilo.
        abortOnError = false
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
}
