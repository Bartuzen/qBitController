package dev.bartuzen.qbitcontroller

import org.gradle.api.JavaVersion as GradleJavaVersion

object Versions {
    const val AppVersion = "2.3.0"
    const val AppVersionCode = 30

    object Android {
        const val CompileSdk = 37
        const val CompileSdkMinor = 2
        const val TargetSdk = 36
        const val MinSdk = 24

        val JavaVersion = GradleJavaVersion.VERSION_21
        const val JvmTarget = "21"
    }
}
