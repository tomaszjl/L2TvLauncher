import java.util.Properties

plugins {
    id("com.android.application") // built-in Kotlin: no kotlin-android plugin
}

val local = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun secret(env: String, property: String): String? = System.getenv(env) ?: local.getProperty(property)
val keystore = secret("KEYSTORE_FILE", "storeFile")?.let { file(it) }?.takeIf { it.exists() }

android {
    namespace = "com.leanbitlab.ltvl"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.tjl.l2shield"
        minSdk = 21
        targetSdk = 36
        // Raise both for every release; the tag must be "v" + versionName
        versionCode = 10007
        versionName = "1.0.0-shield.7"
    }

    // No dependency metadata blob in the APK (IzzyOnDroid/F-Droid)
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures {
        viewBinding = true
    }

    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = keystore
                storePassword = secret("KEYSTORE_PASSWORD", "storePassword")
                keyAlias = secret("KEY_ALIAS", "keyAlias")
                keyPassword = secret("KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // installs next to the release build
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true // Robolectric
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core:1.16.0") // last line with minSdk 21
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.tvprovider:tvprovider:1.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
}
