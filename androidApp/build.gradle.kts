@file:OptIn(ExperimentalEncodingApi::class)

import dev.bartuzen.qbitcontroller.Versions
import java.io.FileInputStream
import java.util.Locale
import java.util.Properties
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.baselineprofile)

    id("dev.bartuzen.qbitcontroller.android-language")
}

android {
    namespace = "dev.bartuzen.qbitcontroller"
    compileSdk {
        version = release(Versions.Android.CompileSdk) {
            minorApiLevel = Versions.Android.CompileSdkMinor
        }
    }

    defaultConfig {
        applicationId = "dev.bartuzen.qbitcontroller"
        minSdk = Versions.Android.MinSdk
        targetSdk = Versions.Android.TargetSdk
        versionCode = Versions.AppVersionCode
        versionName = Versions.AppVersion
    }

    flavorDimensions += "firebase"
    productFlavors {
        create("free") {
            dimension = "firebase"
            isDefault = true
        }
        create("firebase") {
            dimension = "firebase"
        }
    }

    signingConfigs {
        create("release") {
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            val keystoreProperties = Properties()

            if (keystorePropertiesFile.exists()) {
                keystoreProperties.load(FileInputStream(keystorePropertiesFile))
            }

            fun getProperty(vararg name: String): String? {
                val propertyName = name.joinToString("") { it.replaceFirstChar { c -> c.uppercaseChar() } }
                    .replaceFirstChar { it.lowercaseChar() }
                val envName = "QBITCONTROLLER_" + name.joinToString("_").uppercase(Locale.US)
                return keystoreProperties.getProperty(propertyName) ?: System.getenv(envName)
            }

            val base64StoreFile = getProperty("store", "file", "base64")
            if (base64StoreFile != null) {
                val decodedBytes = Base64.decode(base64StoreFile)
                val tempFile = File.createTempFile("keystore-qbitcontroller-", ".jks")
                tempFile.outputStream().use { it.write(decodedBytes) }
                storeFile = tempFile
                tempFile.deleteOnExit()
            } else {
                storeFile = getProperty("store", "file")?.let { file(it) }
            }

            storePassword = getProperty("store", "password")
            keyAlias = getProperty("key", "alias")
            keyPassword = getProperty("key", "password")
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            isDefault = true
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )

            if (System.getenv("QBITCONTROLLER_SIGN_RELEASE") == "true") {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = Versions.Android.JavaVersion
        targetCompatibility = Versions.Android.JavaVersion
    }

    buildFeatures {
        compose = true
    }

    lint {
        disable += listOf("MissingTranslation", "ExtraTranslation")
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    implementation(project(":composeApp"))

    implementation(libs.compose.components.resources)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.material)

    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workManager)

    implementation(libs.fileKit.dialogs)

    implementation(libs.androidx.profileinstaller)

    coreLibraryDesugaring(libs.desugar)
    debugImplementation(libs.compose.ui.tooling)
    baselineProfile(project(":baselineProfile"))

    val firebaseImplementation by configurations
    firebaseImplementation(platform(libs.firebase.bom))
    firebaseImplementation(libs.firebase.analytics)
    firebaseImplementation(libs.firebase.crashlytics)
}

val isFirebaseEnabled = gradle.startParameter.taskRequests.any { task ->
    task.args.any { arg ->
        arg.contains("Firebase")
    }
}
if (isFirebaseEnabled) {
    apply(plugin = libs.plugins.firebase.googleServices.get().pluginId)
    apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
}

afterEvaluate {
    tasks.withType<org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask> {
        source = source.minus(fileTree("build")).asFileTree
    }
}
