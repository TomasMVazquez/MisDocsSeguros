package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WatermarkLayoutTest {

    private val tolerance = 0.001f
    private val advance = 6f

    private fun watermark(x: Float = 0.5f, y: Float = 0.5f, size: Float = 0.05f) = Watermark("Solo alquiler", x, y, size)

    @Test
    fun `given a centred watermark, when placing it, then the font is the size fraction of the page width and the label is centred`() {
        // Given
        val page = 1000f to 1400f

        // When
        val box = WatermarkLayout.box(page.first, page.second, watermark(size = 0.04f), advance)

        // Then
        assertEquals(40f, box.fontSize, tolerance)
        assertEquals(box.left + box.width / 2f, 500f, tolerance)
        assertEquals(box.top + box.height / 2f, 700f, tolerance)
        assertEquals(40f * (advance + 2 * WatermarkLayout.PADDING_X), box.width, tolerance)
        assertEquals(40f * (WatermarkLayout.LINE_HEIGHT + 2 * WatermarkLayout.PADDING_Y), box.height, tolerance)
    }

    @Test
    fun `given the same fractions on a smaller page, when placing it, then the label keeps its relative place and size`() {
        // Given
        val marker = watermark(x = 0.3f, y = 0.8f)

        // When
        val big = WatermarkLayout.box(1000f, 1400f, marker, advance)
        val small = WatermarkLayout.box(500f, 700f, marker, advance)

        // Then
        assertEquals(big.left / 1000f, small.left / 500f, tolerance)
        assertEquals(big.top / 1400f, small.top / 700f, tolerance)
        assertEquals(big.width / 1000f, small.width / 500f, tolerance)
    }

    @Test
    fun `given a centre beyond the left and top edges, when placing it, then the label stays inside the page`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(x = 0f, y = 0f), advance)

        // Then
        assertEquals(0f, box.left, tolerance)
        assertEquals(0f, box.top, tolerance)
    }

    @Test
    fun `given a centre beyond the right and bottom edges, when placing it, then the label ends at the edge`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(x = 1f, y = 1f), advance)

        // Then
        assertEquals(1000f, box.left + box.width, tolerance)
        assertEquals(1400f, box.top + box.height, tolerance)
    }

    @Test
    fun `given a text too long for the page at the chosen size, when placing it, then the font shrinks until the label fits`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(size = WatermarkLayout.MAX_SIZE), advancePerFontUnit = 40f)

        // Then
        assertTrue(box.width <= 1000f)
        assertTrue(box.fontSize < 100f)
        assertTrue(box.left >= 0f)
        assertTrue(box.left + box.width <= 1000f)
    }

    @Test
    fun `given a centre too close to an edge, when clamping it, then it moves in by half the label`() {
        // Then
        assertEquals(0.1f, WatermarkLayout.clampCenter(0.02f, halfExtent = 0.1f), tolerance)
        assertEquals(0.9f, WatermarkLayout.clampCenter(0.98f, halfExtent = 0.1f), tolerance)
        assertEquals(0.4f, WatermarkLayout.clampCenter(0.4f, halfExtent = 0.1f), tolerance)
    }

    @Test
    fun `given a label wider than the page, when clamping its centre, then it stays in the middle`() {
        // Then
        assertEquals(0.5f, WatermarkLayout.clampCenter(0.9f, halfExtent = 0.6f), tolerance)
    }

    @Test
    fun `given sizes outside the range, when clamping them, then they land on the nearest limit`() {
        // Then
        assertEquals(WatermarkLayout.MIN_SIZE, WatermarkLayout.clampSize(0f), tolerance)
        assertEquals(WatermarkLayout.MAX_SIZE, WatermarkLayout.clampSize(1f), tolerance)
        assertEquals(0.05f, WatermarkLayout.clampSize(0.05f), tolerance)
    }
}
