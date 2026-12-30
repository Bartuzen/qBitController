package dev.bartuzen.qbitcontroller.plugin.language

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class GenerateLocalesConfigTask : DefaultTask() {

    private val emptyResourcesElement = "<resources>\\s*</resources>|<resources/>".toRegex()
    private val valuesPrefix = "values(-(b\\+)?)?".toRegex()

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val stringsDir: DirectoryProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generateLocalesConfig() {
        val languages = stringsDir.get().asFileTree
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

        val content = buildString {
            append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
            append("<locale-config xmlns:android=\"http://schemas.android.com/apk/res/android\">\n")
            languages.forEach { language ->
                append("    <locale android:name=\"$language\" />\n")
            }
            append("</locale-config>\n")
        }

        val file = outputFile.get().asFile
        file.parentFile.mkdirs()
        file.writeText(content)
    }
}
