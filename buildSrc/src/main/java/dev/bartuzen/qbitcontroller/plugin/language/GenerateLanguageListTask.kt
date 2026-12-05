package dev.bartuzen.qbitcontroller.plugin.language

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.util.Locale

@CacheableTask
abstract class GenerateLanguageListTask : DefaultTask() {

    private val emptyResourcesElement = "<resources>\\s*</resources>|<resources/>".toRegex()
    private val valuesPrefix = "values(-(b\\+)?)?".toRegex()

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val stringsDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generateLanguageList() {
        val languages = stringsDir.get().asFileTree
            .matching { include("**/strings.xml") }
            .filterNot { it.readText().contains(emptyResourcesElement) }
            .mapNotNull { it.parentFile.name }
            .map {
                it.replaceFirst(valuesPrefix, "")
                    .replace("-r", "-")
                    .replace("+", "-")
                    .takeIf(String::isNotBlank) ?: "en"
            }
            .sorted()

        val content = buildString {
            appendLine("package dev.bartuzen.qbitcontroller.generated")
            appendLine()
            appendLine("val SupportedLanguages = mapOf(")
            languages.forEach { lang ->
                appendLine("""    "$lang" to "${getLanguageDisplayName(lang)}",""")
            }
            appendLine(")")
        }

        val file = outputDir.get().asFile.resolve("dev/bartuzen/qbitcontroller/generated/Languages.kt")
        file.parentFile.mkdirs()
        file.writeText(content)
    }

    private fun getLanguageDisplayName(language: String): String? {
        val locale = when (language) {
            "zh-CN" -> Locale.forLanguageTag("zh-Hans")
            "zh-TW" -> Locale.forLanguageTag("zh-Hant")
            else -> Locale.forLanguageTag(language)
        }
        return locale.getDisplayName(locale).replaceFirstChar { it.uppercase() }
    }
}
