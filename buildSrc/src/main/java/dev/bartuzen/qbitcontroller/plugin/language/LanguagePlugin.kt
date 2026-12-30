package dev.bartuzen.qbitcontroller.plugin.language

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

class LanguagePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val composeResourcesDir = project.layout.projectDirectory.dir("src/commonMain/composeResources")
        val generatedKotlinDir = project.layout.buildDirectory.dir("generated/kotlin")

        project.tasks.register<GenerateLanguageListTask>("generateLanguageList") {
            group = "other"
            description = "Generates the language list file"
            stringsDir.set(composeResourcesDir)
            outputDir.set(generatedKotlinDir)
        }
    }
}
