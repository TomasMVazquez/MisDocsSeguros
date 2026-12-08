package com.applications.toms.misdocsseguros.i18n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-6: screen texts (including accessibility descriptions) come from string resources
 * (`stringResource`, `pluralStringResource`, `UiText`), never from Kotlin literals.
 * `@Preview` functions are skipped: they are not shown to users.
 */
class HardcodedTextPolicyTest {

    @Test
    fun `no hand-written screen texts in Kotlin`() {
        val sources = File("..").canonicalFile.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle", "build-logic") }
            .filter { it.isFile && it.extension == "kt" && "/src/main/" in it.path.replace(File.separatorChar, '/') }
            .toList()
        assertTrue("No sources found: wrong working directory?", sources.isNotEmpty())

        val violations = sources.flatMap { file ->
            hardcodedTextLines(file.readLines()).map { (index, line) -> "${file.path}:${index + 1}: ${line.trim()}" }
        }
        assertTrue("Move these texts to strings.xml (values + values-es):\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    @Test
    fun `detector flags literals and ignores resources, empty strings and previews`() {
        val lines = listOf(
            """Text("Hola")""",
            """Text(text = "Hello", style = x)""",
            """Icon(icon, contentDescription = "Back")""",
            """OutlinedTextField(label = "Name")""",
            """Text(stringResource(R.string.ok))""",
            """Icon(icon, contentDescription = null)""",
            """Text(text = "")""",
            "@PreviewLightDark",
            "@Composable",
            "private fun ScreenPreview() {",
            """    Text("Preview only")""",
            "}",
        )
        assertEquals(listOf(0, 1, 2, 3), hardcodedTextLines(lines).map { it.first })
    }

    private val forbidden = listOf(
        Regex("""\bText\(\s*"(?!")"""),
        Regex("""\b(text|contentDescription|label|placeholder|title|stateDescription)\s*=\s*"(?!")"""),
    )

    private val previewAnnotation = Regex("""^\s*@(\w+\.)*\w*Previews?\w*""")

    /** Index and text of each offending line, skipping the bodies of `@Preview`-annotated functions. */
    private fun hardcodedTextLines(lines: List<String>): List<Pair<Int, String>> {
        var annotatedPreview = false
        var inPreview = false
        return lines.mapIndexedNotNull { index, line ->
            when {
                inPreview -> {
                    if (line.startsWith("}")) inPreview = false
                    null
                }
                previewAnnotation.containsMatchIn(line) -> {
                    annotatedPreview = true
                    null
                }
                annotatedPreview && Regex("""\bfun\b""").containsMatchIn(line) -> {
                    annotatedPreview = false
                    inPreview = !line.trimEnd().endsWith("}")
                    null
                }
                forbidden.any { it.containsMatchIn(line) } -> index to line
                else -> null
            }
        }
    }
}
