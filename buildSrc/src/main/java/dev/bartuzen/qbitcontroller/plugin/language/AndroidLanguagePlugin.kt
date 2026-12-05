package dev.bartuzen.qbitcontroller.plugin.language

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

class AndroidLanguagePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val stringsDir = project.rootProject.project(":composeApp")
            .layout.projectDirectory.dir("src/commonMain/composeResources")

        val localesConfigTask = project.tasks.register<GenerateLocalesConfigTask>("generateLocalesConfig") {
            group = "other"
            description = "Generates the locales configuration file"
            this.stringsDir.set(stringsDir)
            outputFile.set(project.layout.projectDirectory.file("src/main/res/xml/locales_config.xml"))
        }

        val copyLanguagesToAndroidTask = project.tasks.register<CopyLanguagesToAndroidTask>("copyLanguagesToAndroid") {
            group = "other"
            description = "Copies the strings files to the Android project"
            this.stringsDir.set(stringsDir)
            androidResourcesDir.set(project.layout.projectDirectory.dir("src/main/res"))
        }

        project.tasks.named("preBuild") {
            dependsOn(localesConfigTask, copyLanguagesToAndroidTask)
        }
    }
}
