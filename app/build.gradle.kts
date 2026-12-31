import java.util.Properties
import java.util.Random
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun secretProp(name: String, default: String = ""): String =
    (localProps.getProperty(name) ?: System.getenv(name) ?: default).trim()

android {
    namespace = "com.aetherstream.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.aetherstream.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 4
        versionName = "1.0.2"

        val tgApiId = secretProp("TG_API_ID", "0").toIntOrNull() ?: 0
        val tgApiHash = secretProp("TG_API_HASH", "")
        val tmdbApiKey = secretProp("TMDB_API_KEY", "")

        val rng = Random((tgApiId.toLong() shl 32) xor tgApiHash.hashCode().toLong() xor 0x4A7E3C91L)
        val idMask = rng.nextInt()
        val encId = tgApiId xor idMask
        val hashBytes = tgApiHash.toByteArray(Charsets.UTF_8)
        val hashMask = ByteArray(hashBytes.size).also { rng.nextBytes(it) }
        val maskInts = IntArray(hashMask.size) { i -> hashMask[i].toInt() and 0xFF }
        val encHash = IntArray(hashBytes.size) { i -> (hashBytes[i].toInt() xor hashMask[i].toInt()) and 0xFF }

        buildConfigField("int", "TG_A", idMask.toString())
        buildConfigField("int", "TG_B", encId.toString())
        buildConfigField("int[]", "TG_C", "new int[]{${maskInts.joinToString(",")}}")
        buildConfigField("int[]", "TG_D", "new int[]{${encHash.joinToString(",")}}")
        buildConfigField("String", "TMDB_API_KEY", "\"$tmdbApiKey\"")
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = false
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        getByName("debug") {
            val dbgKey = file("${project.rootDir}/app/debug.keystore")
            if (dbgKey.exists()) {
                storeFile = dbgKey
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        create("release") {
            val storePath = secretProp("RELEASE_STORE_FILE")
            if (storePath.isNotBlank()) {
                storeFile = rootProject.file(storePath)
                storePassword = secretProp("RELEASE_STORE_PASSWORD")
                keyAlias = secretProp("RELEASE_KEY_ALIAS")
                keyPassword = secretProp("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("debug") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (secretProp("RELEASE_STORE_FILE").isNotBlank()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
            pickFirsts += "**/libc++_shared.so"
        }
        resources {
            excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "META-INF/DEPENDENCIES")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.5.0-alpha22")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.10.0")
    implementation("app.gyrolet.mpvlib:mpvlib:1.1.1@aar")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")
    implementation("com.google.zxing:core:3.5.3")
}
