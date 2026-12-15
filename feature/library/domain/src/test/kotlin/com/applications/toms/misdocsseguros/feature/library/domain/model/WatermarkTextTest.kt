package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatermarkTextTest {

    @Test
    fun `given a text with spaces around it, when composing without date, then it comes back trimmed`() {
        // When
        val text = WatermarkText.of("  Solo alquiler  ", includeDate = false, dateLabel = "14/12/2026")

        // Then
        assertEquals("Solo alquiler", text)
    }

    @Test
    fun `given a text and the date option, when composing, then the date follows the text`() {
        // When
        val text = WatermarkText.of("Solo alquiler", includeDate = true, dateLabel = "14/12/2026")

        // Then
        assertEquals("Solo alquiler · 14/12/2026", text)
    }

    @Test
    fun `given only spaces, when composing, then there is no watermark`() {
        // When
        val text = WatermarkText.of("   ", includeDate = false, dateLabel = "14/12/2026")

        // Then
        assertNull(text)
    }

    @Test
    fun `given an empty text and the date option, when composing, then there is still no watermark`() {
        // When
        val text = WatermarkText.of("", includeDate = true, dateLabel = "14/12/2026")

        // Then
        assertNull(text)
    }

    @Test
    fun `given a text longer than the limit, when limiting it, then it is cut at the limit`() {
        // When
        val limited = WatermarkText.limit("a".repeat(WatermarkText.MAX_LENGTH + 10))

        // Then
        assertEquals(WatermarkText.MAX_LENGTH, limited.length)
    }

    @Test
    fun `given a text within the limit, when limiting it, then it is unchanged`() {
        // When
        val limited = WatermarkText.limit("Solo alquiler ")

        // Then
        assertEquals("Solo alquiler ", limited)
    }
}
