package com.applications.toms.misdocsseguros.i18n

import java.io.File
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
        assertTrue("Move these texts to :core:ui strings (values + values-es):\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    private val forbidden = listOf(
        Regex("""\b(Basic)?Text\(\s*"(?!")"""),
        Regex("""\b(text|contentDescription|placeholder|title|stateDescription|onClickLabel)\s*=\s*"(?!")"""),
    )

    /** `label = "…"` is a screen text, except in Compose animation APIs where it is only a debug name. */
    private val labelLiteral = Regex("""\blabel\s*=\s*"(?!")""")
    private val animationApi = Regex("""\b(animate\w*AsState|updateTransition|rememberInfiniteTransition|Crossfade|AnimatedContent|animateValue|animate\w*)\(""")

    private val previewAnnotation = Regex("""(^|\s)@(\w+\.)*\w*Previews?\w*""")
    private val funDeclaration = Regex("""\bfun\b""")
    private val otherDeclaration = Regex("""\b(class|object|interface|val|var|typealias)\b""")

    /**
     * Index and text of each offending line, skipping the bodies of `@Preview`-annotated functions
     * (block or expression bodies, top-level or nested; braces are counted from the `fun` line).
     * Known limit: a literal on a different line from its `Text(` call is not detected.
     */
    private fun hardcodedTextLines(lines: List<String>): List<Pair<Int, String>> {
        var pendingPreview = false
        var inPreview = false
        var depth = 0
        var sawBrace = false
        return lines.mapIndexedNotNull { index, line ->
            if (!inPreview && previewAnnotation.containsMatchIn(line)) pendingPreview = true
            var startsPreview = false
            if (!inPreview && pendingPreview) {
                when {
                    funDeclaration.containsMatchIn(line) -> {
                        pendingPreview = false
                        inPreview = true
                        startsPreview = true
                        depth = 0
                        sawBrace = false
                    }
                    otherDeclaration.containsMatchIn(line) -> pendingPreview = false
                }
            }
            if (inPreview) {
                depth += line.count { it == '{' } - line.count { it == '}' }
                if ('{' in line) sawBrace = true
                val bodyFollows = line.trimEnd().endsWith("=")
                val signatureContinues = startsPreview && '=' !in line
                inPreview = when {
                    sawBrace -> depth > 0
                    else -> bodyFollows || signatureContinues
                }
                return@mapIndexedNotNull null
            }
            val violates = forbidden.any { it.containsMatchIn(line) } ||
                (labelLiteral.containsMatchIn(line) && !animationApi.containsMatchIn(line))
            if (violates) index to line else null
        }
    }
}
