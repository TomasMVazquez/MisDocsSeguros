package com.applications.toms.misdocsseguros.a11y

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-7: static checks that keep text readable at large font scales, touch targets at 48 dp and
 * TalkBack descriptions meaningful. A line may opt out with `// a11y: <reason>` approved in a spec.
 */
class AccessibilityPolicyTest {

    @Test
    fun `given the app sources, when they are scanned, then no line breaks the accessibility rules`() {
        // Given
        val sources = File("..").canonicalFile.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle", "build-logic") }
            .filter { it.isFile && it.extension == "kt" && "/src/main/" in it.path.replace(File.separatorChar, '/') }
            .toList()
        assertTrue("No sources found: wrong working directory?", sources.isNotEmpty())

        // When
        val violations = sources.flatMap { file ->
            val lines = file.readLines()
            accessibilityViolations(lines).map { index -> "${file.path}:${index + 1}: ${lines[index].trim()}" }
        }

        // Then
        assertTrue("Accessibility rules broken (compose-accessibility skill):\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    private val forbidden = listOf(
        Regex("""\bmaxLines\s*=\s*1\b"""),
        Regex("""\bTextOverflow\.Ellipsis\b"""),
        Regex("""\bLocalMinimumInteractiveComponentSize\s+provides\b"""),
        Regex("""\bLocalMinimumInteractiveComponentEnforcement\s+provides\s+false\b"""),
        Regex("\\bcontentDescription\\s*=\\s*\"\""),
    )
    private val approvedException = Regex("""//\s*a11y:\s*\S""")

    private fun accessibilityViolations(lines: List<String>): List<Int> =
        lines.indices.filter { index ->
            val line = lines[index]
            forbidden.any { it.containsMatchIn(line) } && !approvedException.containsMatchIn(line)
        }
}
