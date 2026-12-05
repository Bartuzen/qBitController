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
        compileSdk = Versions.Android.CompileSdk
        minSdk = Versions.Android.MinSdk

        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(Versions.Android.JvmTarget))
        }
    }

    jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(libs.androidx.lifecycle.viewModel)
            }
        }
    }
}