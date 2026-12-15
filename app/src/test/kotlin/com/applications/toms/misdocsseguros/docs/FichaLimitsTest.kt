package com.applications.toms.misdocsseguros.docs

import java.io.File
import javax.imageio.ImageIO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FichaLimitsTest {

    private val store = File(File("..").canonicalFile, "docs/store")
    private val listings = listOf("ficha-es.md", "ficha-en.md")

    private fun blocks(file: String): Map<String, List<String>> {
        val text = File(store, file).readText()
        val section = Regex("""^#{2,3} (Título|Descripción corta|Descripción larga)[^\n]*\n+```\n(.*?)\n```""", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))
        return section.findAll(text).groupBy({ it.groupValues[1] }, { it.groupValues[2] })
    }

    @Test
    fun `given each listing, when its fields are read, then title, short and long description fit the Play limits`() {
        listings.forEach { file ->
            // Given
            val fields = blocks(file)

            // When
            val titles = fields.getValue("Título")
            val short = fields.getValue("Descripción corta")
            val long = fields.getValue("Descripción larga")

            // Then
            assertTrue("$file: no titles", titles.isNotEmpty())
            titles.forEach { assertTrue("$file title too long (${it.length}): $it", it.length <= 30) }
            assertEquals("$file: one short description", 1, short.size)
            assertTrue("$file short description (${short[0].length})", short[0].length <= 80)
            assertEquals("$file: one long description", 1, long.size)
            assertTrue("$file long description (${long[0].length})", long[0].length in 1..4000)
        }
    }

    @Test
    fun `given each listing, when its text is read, then it promises nothing the app does not do`() {
        val forbidden = listOf("nube", "cloud", "OCR", "reconocimiento", "recognition", "sincroniz", "sync")
        listings.forEach { file ->
            // Given
            val text = File(store, file).readText().lowercase()

            // When
            val found = forbidden.filter { text.contains(it.lowercase()) }

            // Then
            assertTrue("$file promises: $found", found.isEmpty())
        }
    }

    @Test
    fun `given the feature graphics, when their size is read, then each is 1024 by 500 without transparency`() {
        listOf("grafico-funciones-es.png", "grafico-funciones-en.png").forEach { file ->
            // Given
            val image = ImageIO.read(File(store, file))

            // When / Then
            assertEquals(file, 1024, image.width)
            assertEquals(file, 500, image.height)
            assertFalse("$file has alpha", image.colorModel.hasAlpha())
        }
    }
}
