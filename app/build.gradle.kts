plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

val oracleKeystorePath = System.getenv("ORACLE_KEYSTORE_PATH")
val oracleKeystorePassword = System.getenv("ORACLE_KEYSTORE_PASSWORD")
val oracleKeyAlias = System.getenv("ORACLE_KEY_ALIAS")
val oracleKeyPassword = System.getenv("ORACLE_KEY_PASSWORD")
val hasOracleSigning = listOf(
    oracleKeystorePath, oracleKeystorePassword, oracleKeyAlias, oracleKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.yahyasleem.oracle"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.yahyasleem.oracle"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (hasOracleSigning) {
            create("persistentDebug") {
                storeFile = file(oracleKeystorePath!!)
                storePassword = oracleKeystorePassword
                keyAlias = oracleKeyAlias
                keyPassword = oracleKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            if (hasOracleSigning) {
                signingConfig = signingConfigs.getByName("persistentDebug")
            }
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.windowsize)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    // Networking/serialization for the OpenRouter adapter (Apache-2.0):
    // OkHttp provides cancellable streaming HTTP with explicit timeouts;
    // kotlinx-serialization provides type-safe JSON without hand-rolled parsers.
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    // Room local persistence for durable conversations (Apache-2.0, AndroidX).
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)

    debugImplementation(libs.androidx.ui.tooling)
}
