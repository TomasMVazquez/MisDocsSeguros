package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WatermarkLayoutTest {

    private val tolerance = 0.001f
    private val advance = 6f

    private fun watermark(x: Float = 0.5f, y: Float = 0.5f, size: Float = 0.05f, rotation: Float = 0f) =
        Watermark("Solo alquiler", x, y, size, rotation)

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

    @Test
    fun `given a label turned 90 degrees, when measuring it, then its rotated bounds swap width and height`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(rotation = 90f), advance)

        // Then
        assertEquals(box.height, box.rotatedWidth, tolerance)
        assertEquals(box.width, box.rotatedHeight, tolerance)
    }

    @Test
    fun `given a label turned 45 degrees, when measuring it, then its rotated bounds are the same on both axes`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(rotation = 45f), advance)

        // Then
        assertEquals(box.rotatedWidth, box.rotatedHeight, tolerance)
        assertEquals(45f, box.rotation, tolerance)
    }

    @Test
    fun `given a turned label dragged to the left edge, when placing it, then its turned bounds touch the edge`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(x = 0f, rotation = 90f), advance)

        // Then
        assertEquals(0f, box.centerX - box.rotatedWidth / 2f, tolerance)
    }

    @Test
    fun `given a turned label dragged to the bottom edge, when placing it, then its turned bounds end at the edge`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(y = 1f, rotation = 45f), advance)

        // Then
        assertEquals(1400f, box.centerY + box.rotatedHeight / 2f, tolerance)
    }

    @Test
    fun `given a long text turned 45 degrees, when placing it, then the turned label fits inside the page`() {
        // When
        val box = WatermarkLayout.box(1000f, 1400f, watermark(x = 0f, y = 0f, size = WatermarkLayout.MAX_SIZE, rotation = 45f), advancePerFontUnit = 40f)

        // Then
        assertTrue(box.rotatedWidth <= 1000f + tolerance)
        assertTrue(box.rotatedHeight <= 1400f + tolerance)
        assertTrue(box.centerX - box.rotatedWidth / 2f >= -tolerance)
        assertTrue(box.centerY - box.rotatedHeight / 2f >= -tolerance)
    }

    @Test
    fun `given values outside the style ranges, when clamping them, then they land on the nearest limit`() {
        // Then
        assertEquals(-90f, WatermarkLayout.clampRotation(-200f), tolerance)
        assertEquals(90f, WatermarkLayout.clampRotation(200f), tolerance)
        assertEquals(15f, WatermarkLayout.clampRotation(15f), tolerance)
        assertEquals(0.2f, WatermarkLayout.clampTextOpacity(0f), tolerance)
        assertEquals(1f, WatermarkLayout.clampTextOpacity(3f), tolerance)
        assertEquals(0.1f, WatermarkLayout.clampSecurityLayer(0f), tolerance)
        assertEquals(0.5f, WatermarkLayout.clampSecurityLayer(1f), tolerance)
    }

    @Test
    fun `given a colour and an opacity, when building the text colour, then it keeps the colour and scales the alpha`() {
        // When
        val full = WatermarkLayout.textArgb(WatermarkColor.RED, 1f)
        val half = WatermarkLayout.textArgb(WatermarkColor.RED, 0.5f)

        // Then
        assertEquals(0xFFD32F2F.toInt(), full)
        assertEquals(0x80D32F2F.toInt(), half)
    }

    @Test
    fun `given a layer intensity, when building its colour, then it is dark grey with that alpha`() {
        // Then
        assertEquals(0x40404040, WatermarkLayout.securityLayerArgb(0.25f))
        assertEquals(0x80404040.toInt(), WatermarkLayout.securityLayerArgb(0.5f))
    }

    @Test
    fun `given the five colours, when listing them, then white is first and each has a distinct colour`() {
        // Then
        assertEquals(WatermarkColor.WHITE, WatermarkColor.entries.first())
        assertEquals(5, WatermarkColor.entries.map { it.rgb }.toSet().size)
    }
}
