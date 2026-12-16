import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Signing credentials are read from local.properties (git-ignored) so they are
// never committed to the repository. Without them the release build is simply
// left unsigned.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
// CI signing (GitHub Actions secrets) takes precedence; local.properties is
// the developer fallback. Keystore itself is never committed.
val envStoreFile = System.getenv("FORGE_KEYSTORE")?.takeIf { it.isNotBlank() }
val releaseStoreFile = envStoreFile ?: localProps.getProperty("AERO_STORE_FILE")
val hasReleaseSigning = releaseStoreFile != null

android {
    namespace = "com.aero.voice"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aero.voice"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.0-bn"

        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++17"
            }
        }
        ndk {
            abiFilters += "arm64-v8a"
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = if (envStoreFile != null) file(releaseStoreFile!!) else rootProject.file(releaseStoreFile!!)
                storePassword = System.getenv("FORGE_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
                    ?: localProps.getProperty("AERO_STORE_PASSWORD")
                keyAlias = System.getenv("FORGE_KEY_ALIAS")?.takeIf { it.isNotBlank() }
                    ?: localProps.getProperty("AERO_KEY_ALIAS")
                keyPassword = System.getenv("FORGE_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
                    ?: localProps.getProperty("AERO_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.camera:camera-core:1.3.4")
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.camera:camera-view:1.3.4")
}
