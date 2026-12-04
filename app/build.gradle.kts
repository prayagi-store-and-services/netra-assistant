import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.prayagi.netraassistant"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.prayagi.netraassistant"
        minSdk = 26
        targetSdk = 34
        versionCode = 20
        versionName = "0.8.0-beta.3"
    }

    // Release signing: scaffold only. Reads keystore.properties if present
    // (never committed). No key exists yet; builds fall back to debug signing.
    val ksFile = rootProject.file("keystore.properties")
    val hasKey = ksFile.exists()
    if (hasKey) {
        val props = Properties().apply { ksFile.inputStream().use { load(it) } }
        signingConfigs {
            create("release") {
                storeFile = file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Never ship a debug-signed release: fail only when a release task is actually requested,
            // so debug builds and CI without a keystore keep working.
            if (hasKey) signingConfig = signingConfigs.getByName("release")
        }
    }

    gradle.taskGraph.whenReady {
        val releaseRequested = allTasks.any { it.path.endsWith(":assembleRelease") || it.path.endsWith(":bundleRelease") }
        if (releaseRequested && !hasKey) {
            throw GradleException("Release build refused: keystore.properties is missing. A production release must use the release keystore; debug signing is not allowed for releases.")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
