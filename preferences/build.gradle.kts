import dev.bartuzen.qbitcontroller.Versions
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "dev.bartuzen.qbitcontroller.preferences"
        compileSdk {
            version = release(Versions.Android.CompileSdk) {
                minorApiLevel = Versions.Android.CompileSdkMinor
            }
        }
        minSdk = Versions.Android.MinSdk

        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(Versions.Android.JvmTarget))
        }
    }

    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(libs.compose.material3)
                implementation(libs.compose.icons.extended)
                implementation(libs.androidx.lifecycle.viewModel)
            }
        }
    }
}