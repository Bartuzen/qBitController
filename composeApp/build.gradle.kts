@file:Suppress("UnstableApiUsage")

import dev.bartuzen.qbitcontroller.Versions
import org.gradle.internal.extensions.core.serviceOf
import org.gradle.internal.os.OperatingSystem
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.buildConfig)

    id("dev.bartuzen.qbitcontroller.language")
    id("dev.bartuzen.qbitcontroller.ios")
}

kotlin {
    android {
        namespace = "dev.bartuzen.qbitcontroller.library"
        compileSdk {
            version = release(Versions.Android.CompileSdk) {
                minorApiLevel = Versions.Android.CompileSdkMinor
            }
        }
        minSdk = Versions.Android.MinSdk

        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(Versions.Android.JvmTarget))

            freeCompilerArgs.addAll(
                "-opt-in=com.google.accompanist.permissions.ExperimentalPermissionsApi",
            )
        }

        androidResources {
            enable = true
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm("desktop") {
        compilerOptions {
            freeCompilerArgs.addAll(
                "-opt-in=kotlinx.coroutines.FlowPreview",
            )
        }
    }

    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xexpect-actual-classes",
            "-Xcontext-parameters",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi",
            "-opt-in=kotlinx.serialization.ExperimentalSerializationApi",
            "-opt-in=kotlin.time.ExperimentalTime"
        )
    }

    sourceSets {
        val commonMain by getting {
            kotlin.srcDir(tasks.named("generateLanguageList"))

            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.androidx.lifecycle.viewModel)
                implementation(libs.androidx.lifecycle.runtime.compose)
                implementation(libs.compose.icons.extended)

                implementation(libs.compose.ui.util)
                implementation(libs.compose.ui.backHandler)
                implementation(libs.compose.windowSizeClass)

                implementation(libs.compose.navigation)

                implementation(libs.coroutines.core)

                implementation(libs.kotlinxSerialization)
                implementation(libs.kotlinx.datetime)

                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewModel)
                implementation(libs.koin.compose.viewModel.navigation)

                implementation(libs.ktor.core)
                implementation(libs.ktor.contentNegotiation)
                implementation(libs.ktor.serialization.json)
                implementation(libs.ktor.auth)

                implementation(libs.coil)
                implementation(libs.coil.ktor)
                implementation(libs.coil.svg)

                implementation(libs.htmlConverter)

                implementation(project(":preferences"))

                implementation(libs.multiplatformSettings)

                implementation(libs.materialKolor)

                implementation(libs.fileKit.core)
                implementation(libs.fileKit.dialogs)

                implementation(libs.reorderable)

                implementation(libs.autolinktext)

                implementation(libs.composePipette)
            }
        }

        val nonAndroidMain by creating {
            dependsOn(commonMain)
        }

        val jvmMain by creating {
            dependsOn(commonMain)
            dependencies {
                implementation(libs.ktor.okhttp)

                implementation(project.dependencies.platform(libs.okhttp.bom))
                implementation(libs.okhttp.doh)
            }
        }

        val desktopMain by getting {
            dependsOn(jvmMain)
            dependsOn(nonAndroidMain)
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }

        val androidMain by getting {
            dependsOn(jvmMain)
            dependencies {
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.androidx.appcompat)
                implementation(libs.coroutines.android)

                implementation(libs.koin.android)
                implementation(libs.koin.androidx.workManager)

                implementation(libs.material)

                implementation(libs.accompanist.permissions)

                implementation(libs.work.runtime)
            }
        }

        val iosMain by creating {
            dependsOn(commonMain)
            dependsOn(nonAndroidMain)
            dependencies {
                implementation(libs.ktor.darwin)
            }
        }

        val iosArm64Main by getting {
            dependsOn(iosMain)
        }
        val iosSimulatorArm64Main by getting {
            dependsOn(iosMain)
        }
    }
}

buildConfig {
    packageName("dev.bartuzen.qbitcontroller.generated")

    buildConfigField("Version", Versions.AppVersion)
    buildConfigField("SourceCodeUrl", "https://github.com/Bartuzen/qBitController")

    // Desktop only
    buildConfigField("EnableUpdateChecker", true)
    buildConfigField("LatestReleaseUrl", "https://api.github.com/repos/Bartuzen/qBitController/releases/latest")
}

compose.resources {
    publicResClass = true
}

compose.desktop {
    application {
        mainClass = "dev.bartuzen.qbitcontroller.MainKt"

        nativeDistributions {
            val isMacOS = OperatingSystem.current().isMacOsX
            val formats = listOfNotNull(
                TargetFormat.Dmg,
                TargetFormat.Msi,
                // https://youtrack.jetbrains.com/issue/CMP-3814
                TargetFormat.AppImage.takeIf { !isMacOS }
            ).toTypedArray()

            targetFormats(*formats)
            packageName = "qBitController"
            packageVersion = Versions.AppVersion

            linux {
                iconFile.set(project.file("icon.png"))
                modules("jdk.security.auth")
            }

            windows {
                iconFile.set(project.file("icon.ico"))
                upgradeUuid = "c4421e97-03f4-405b-9655-4db49ad3ab82"
                shortcut = true
                fileAssociation(
                    mimeType = "application/x-bittorrent",
                    extension = "torrent",
                    description = "BitTorrent File",
                    iconFile = project.file("icon.ico"),
                )
            }

            macOS {
                iconFile.set(project.file("icon.icns"))

                val emptyResourcesElement = "<resources>\\s*</resources>|<resources/>".toRegex()
                val valuesPrefix = "values(-(b\\+)?)?".toRegex()
                val languages = project.fileTree("${project.projectDir}/src/commonMain/composeResources/")
                    .matching { include("**/strings.xml") }
                    .filterNot { it.readText().contains(emptyResourcesElement) }
                    .mapNotNull { it.parentFile.name }
                    .sorted()
                    .map {
                        it.replaceFirst(valuesPrefix, "")
                            .replace("-r", "-")
                            .replace("+", "-")
                            .takeIf(String::isNotBlank) ?: "en"
                    }

                infoPlist {
                    this.extraKeysRawXml = buildString {
                        appendLine("<key>CFBundleLocalizations</key>")
                        appendLine("<array>")
                        languages.forEach {
                            appendLine("    <string>$it</string>")
                        }
                        appendLine("</array>")
                    }
                }
            }
        }

        buildTypes {
            release {
                proguard {
                    configurationFiles.from("proguard-rules-desktop.pro")
                }
            }
        }
    }
}

afterEvaluate {
    tasks.withType<ConfigurableKtLintTask> {
        source = source.minus(fileTree("build")).asFileTree
    }
}

listOf("" to "main", "Release" to "main-release").forEach { (buildType, buildFolder) ->
    val appId = "dev.bartuzen.qbitcontroller"
    val buildDir = layout.buildDirectory.get()
    val flatpakDir = "$buildDir/flatpak"

    tasks.register("prepare${buildType}Flatpak") {
        dependsOn("package${buildType}AppImage")
        doLast {
            delete {
                delete("$flatpakDir/bin/")
                delete("$flatpakDir/lib/")
            }
            copy {
                from("$buildDir/compose/binaries/$buildFolder/app/qBitController/")
                into("$flatpakDir/")
            }
            copy {
                from("$projectDir/src/desktopMain/composeResources/drawable/icon-rounded.svg")
                into("$flatpakDir/")
                rename { "icon.svg" }
            }
            copy {
                from("$projectDir/src/desktopMain/resources/flatpak/manifest.yml")
                into("$flatpakDir/")
                rename { "$appId.yml" }
            }
            copy {
                from("$projectDir/src/desktopMain/resources/flatpak/qbitcontroller.desktop")
                into("$flatpakDir/")
                rename { "$appId.desktop" }
            }
        }
    }

    tasks.register("bundle${buildType}Flatpak") {
        dependsOn("prepare${buildType}Flatpak")
        doLast {
            serviceOf<ExecOperations>().exec {
                workingDir(flatpakDir)
                val buildCommand = listOf(
                    "flatpak-builder",
                    "--disable-rofiles-fuse",
                    "--force-clean",
                    "--state-dir=build/flatpak-builder",
                    "--repo=build/flatpak-repo",
                    "build/flatpak-target",
                    "$appId.yml",
                )
                commandLine(buildCommand)
            }
            serviceOf<ExecOperations>().exec {
                workingDir(flatpakDir)
                val bundleCommand = listOf(
                    "flatpak",
                    "build-bundle",
                    "build/flatpak-repo",
                    "qBitController.flatpak",
                    appId,
                )
                commandLine(bundleCommand)
            }
        }
    }

    tasks.register("install${buildType}Flatpak") {
        dependsOn("prepare${buildType}Flatpak")
        doLast {
            serviceOf<ExecOperations>().exec {
                workingDir(flatpakDir)
                val installCommand = listOf(
                    "flatpak-builder",
                    "--install",
                    "--user",
                    "--force-clean",
                    "--state-dir=build/flatpak-builder",
                    "--repo=build/flatpak-repo",
                    "build/flatpak-target",
                    "$appId.yml",
                )
                commandLine(installCommand)
            }
        }
    }

    tasks.register("run${buildType}Flatpak") {
        dependsOn("install${buildType}Flatpak")
        doLast {
            serviceOf<ExecOperations>().exec {
                val runCommand = listOf(
                    "flatpak",
                    "run",
                    appId,
                )
                commandLine(runCommand)
            }
        }
    }
}

tasks.matching { it.name.contains("Flatpak") }.configureEach {
    notCompatibleWithConfigurationCache("")
}