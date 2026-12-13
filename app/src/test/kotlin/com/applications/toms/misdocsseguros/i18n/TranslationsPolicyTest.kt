package com.applications.toms.misdocsseguros.i18n

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * HU-6: English lives in `values/` (default for any unsupported language) and Spanish in
 * `values-es/`. Every translatable string, plural and string array of each module exists in both,
 * with no orphan keys, and non-translatable strings (e.g. the brand) are never translated. All
 * texts live in `:core:ui`. Gradle runs JVM unit tests with the :app directory as working dir, so
 * the project root is its parent.
 */
class TranslationsPolicyTest {

    private companion object {
        const val CORE_UI_RES = "core/ui/src/main/res"
    }

    @Test
    fun `every translatable text exists in English and Spanish`() {
        val root = File("..").canonicalFile
        val resDirs = root.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle", "build-logic") }
            .filter { it.isDirectory && it.name == "res" && it.invariantPath().endsWith("/src/main/res") }
            .filter { File(it, "values").isDirectory }
            .toList()
        assertTrue("No res folders found: wrong working directory?", resDirs.isNotEmpty())

        val problems = resDirs.flatMap { res ->
            translationProblems(
                module = res.relativeTo(root).invariantPath(),
                english = readTexts(File(res, "values")),
                spanish = readTexts(File(res, "values-es")),
            )
        }
        assertTrue("Fix the translations:\n${problems.joinToString("\n")}", problems.isEmpty())
    }

    @Test
    fun `given the project modules, when listing the texts, then they all live in core ui`() {
        // Given
        val root = File("..").canonicalFile

        // When
        val outsideCoreUi = root.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle", "build-logic") }
            .filter { it.isDirectory && it.invariantPath().endsWith("/src/main/res") }
            .filterNot { it.relativeTo(root).invariantPath() == CORE_UI_RES }
            .flatMap { res ->
                res.listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty().flatMap { values ->
                    readTexts(values).keys.map { "${values.relativeTo(root).invariantPath()}: '$it'" }
                }
            }
            .toList()

        // Then
        assertTrue("Move these texts to $CORE_UI_RES:\n${outsideCoreUi.joinToString("\n")}", outsideCoreUi.isEmpty())
    }

    @Test
    fun `comparison reports missing, orphan and wrongly translated keys`() {
        val english = mapOf("ok" to true, "missing" to true, "brand" to false)
        val spanish = mapOf("ok" to true, "orphan" to true, "brand" to true)
        assertEquals(
            listOf(
                "m: 'missing' missing in values-es",
                "m: 'orphan' only in values-es (missing in English values)",
                "m: 'brand' is translatable=\"false\" but is in values-es",
            ),
            translationProblems("m", english, spanish),
        )
        assertEquals(emptyList<String>(), translationProblems("m", mapOf("ok" to true, "brand" to false), mapOf("ok" to true)))
    }

    /** Problems between the English (default) and Spanish texts of one module; names map to `translatable`. */
    private fun translationProblems(module: String, english: Map<String, Boolean>, spanish: Map<String, Boolean>): List<String> {
        val translatable = english.filterValues { it }.keys
        val notTranslatable = english.filterValues { !it }.keys
        return (translatable - spanish.keys).map { "$module: '$it' missing in values-es" } +
            (spanish.keys - english.keys).map { "$module: '$it' only in values-es (missing in English values)" } +
            (spanish.keys intersect notTranslatable).map { "$module: '$it' is translatable=\"false\" but is in values-es" }
    }

    /** Name → translatable, for `<string>`, `<plurals>` and `<string-array>` in the folder's XML files. */
    private fun readTexts(dir: File): Map<String, Boolean> {
        if (!dir.isDirectory) return emptyMap()
        val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        return dir.listFiles { f -> f.extension == "xml" }.orEmpty().flatMap { file ->
            val root = builder.parse(file).documentElement
            root.childElements()
                .filter { it.tagName in setOf("string", "plurals", "string-array") }
                .map { it.getAttribute("name") to (it.getAttribute("translatable") != "false") }
        }.toMap()
    }

    private fun Element.childElements(): List<Element> =
        (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()

    private fun File.invariantPath(): String = path.replace(File.separatorChar, '/')
}
