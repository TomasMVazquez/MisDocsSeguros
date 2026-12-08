package com.applications.toms.misdocsseguros.feature.library.presentation.viewer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ZoomMathTest {

    private val viewport = Viewport(width = 1_000f, height = 2_000f)
    private val delta = 0.001f

    @Test
    fun `given the fitted image, when double tapping its centre, then it zooms to the double tap scale without moving`() {
        // Given
        val fitted = ZoomState()

        // When
        val zoomed = fitted.doubleTapped(viewport, tapX = 500f, tapY = 1_000f)

        // Then
        assertEquals(ZoomState(scale = DOUBLE_TAP_SCALE), zoomed)
    }

    @Test
    fun `given the fitted image, when double tapping a point, then that point stays under the finger`() {
        // Given
        val fitted = ZoomState()

        // When
        val zoomed = fitted.doubleTapped(viewport, tapX = 700f, tapY = 1_200f)

        // Then
        assertEquals(DOUBLE_TAP_SCALE, zoomed.scale, delta)
        assertEquals(-300f, zoomed.offsetX, delta) // (500 - 700) * (2.5 - 1)
        assertEquals(-300f, zoomed.offsetY, delta) // (1000 - 1200) * (2.5 - 1)
    }

    @Test
    fun `given a zoomed image, when double tapping, then it goes back to the fitted image`() {
        // Given
        val zoomed = ZoomState(scale = 3f, offsetX = 200f, offsetY = -100f)

        // When
        val result = zoomed.doubleTapped(viewport, tapX = 10f, tapY = 10f)

        // Then
        assertEquals(ZoomState(), result)
        assertFalse(result.isZoomed)
    }

    @Test
    fun `given a zoomed image, when pinching far out, then the scale stops at the maximum`() {
        // Given
        val zoomed = ZoomState(scale = 4f)

        // When
        val result = zoomed.transformed(viewport, centroidX = 500f, centroidY = 1_000f, panX = 0f, panY = 0f, zoomChange = 3f)

        // Then
        assertEquals(MAX_SCALE, result.scale, delta)
    }

    @Test
    fun `given a zoomed and moved image, when pinching far in, then it returns to the fitted image`() {
        // Given
        val zoomed = ZoomState(scale = 2f, offsetX = 300f, offsetY = 300f)

        // When
        val result = zoomed.transformed(viewport, centroidX = 100f, centroidY = 100f, panX = 0f, panY = 0f, zoomChange = 0.1f)

        // Then
        assertEquals(ZoomState(), result)
    }

    @Test
    fun `given a zoomed image, when dragging past an edge, then it stops at the edge of the image`() {
        // Given
        val zoomed = ZoomState(scale = 2f)

        // When
        val result = zoomed.transformed(viewport, centroidX = 500f, centroidY = 1_000f, panX = 5_000f, panY = -5_000f, zoomChange = 1f)

        // Then
        assertEquals(500f, result.offsetX, delta) // (2 - 1) * 1000 / 2
        assertEquals(-1_000f, result.offsetY, delta) // (2 - 1) * 2000 / 2
    }

    @Test
    fun `given the fitted image, when dragging, then it does not move`() {
        // Given
        val fitted = ZoomState()

        // When
        val result = fitted.transformed(viewport, centroidX = 500f, centroidY = 1_000f, panX = 300f, panY = 300f, zoomChange = 1f)

        // Then
        assertEquals(ZoomState(), result)
    }

    @Test
    fun `given a zoomed image, when pinching around a point, then that point stays under the fingers`() {
        // Given
        val fitted = ZoomState()

        // When
        val result = fitted.transformed(viewport, centroidX = 700f, centroidY = 1_000f, panX = 0f, panY = 0f, zoomChange = 2f)

        // Then
        assertEquals(2f, result.scale, delta)
        assertEquals(-200f, result.offsetX, delta) // (500 - 700) * (2 - 1)
        assertEquals(0f, result.offsetY, delta)
    }
}
