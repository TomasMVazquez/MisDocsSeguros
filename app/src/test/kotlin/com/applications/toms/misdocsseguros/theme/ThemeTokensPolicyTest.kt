package com.applications.toms.misdocsseguros.theme

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-5: screens take colors and sizes from the theme. Only the design system package of :core:ui
 * may write colors (`Color(0x…)`, `Color.Red`) or `dp`/`sp` literals. Gradle runs JVM unit tests
 * with the :app directory as working dir, so the project root is its parent.
 */
class ThemeTokensPolicyTest {

    private val forbidden = listOf(
        Regex("""\bColor\(\s*0x"""),
        Regex("""\bColor\.(Black|White|Red|Green|Blue|Yellow|Cyan|Magenta|Gray|DarkGray|LightGray)\b"""),
        Regex("""\b\d+(\.\d+)?f?\.(dp|sp)\b"""),
    )

    @Test
    fun `no hand-written colors or sizes outside the design system`() {
        val sources = File("..").canonicalFile.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle", "build-logic") }
            .filter { it.isFile && it.extension == "kt" && "/src/main/" in it.invariantPath() }
            .filterNot { "/designsystem/" in it.invariantPath() }
            .toList()
        assertTrue("No sources found: wrong working directory?", sources.isNotEmpty())

        val violations = sources.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                "${file.path}:${index + 1}: ${line.trim()}".takeIf { forbidden.any { it.containsMatchIn(line) } }
            }
        }
        assertTrue("Use MaterialTheme tokens instead:\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    private fun File.invariantPath(): String = path.replace(File.separatorChar, '/')
}
