package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CropHitTestTest {

    private val full = CropFrameUi(0f, 0f, 1f, 1f, 100, 100)
    private val inner = CropFrameUi(0.2f, 0.2f, 0.8f, 0.8f, 60, 60)

    private fun hit(frame: CropFrameUi, x: Float, y: Float) = handleAt(frame, x, y, width = 1000f, height = 2000f, radius = 48f)

    @Test
    fun `given the full frame, when touching near each corner, then that corner is grabbed`() {
        assertEquals(CropHandle.TopLeft, hit(full, 5f, 5f))
        assertEquals(CropHandle.TopRight, hit(full, 995f, 10f))
        assertEquals(CropHandle.BottomLeft, hit(full, 3f, 1990f))
        assertEquals(CropHandle.BottomRight, hit(full, 990f, 1995f))
    }

    @Test
    fun `given the full frame, when touching the middle of each side, then that edge is grabbed`() {
        assertEquals(CropHandle.Top, hit(full, 500f, 4f))
        assertEquals(CropHandle.Bottom, hit(full, 500f, 1996f))
        assertEquals(CropHandle.Left, hit(full, 3f, 1000f))
        assertEquals(CropHandle.Right, hit(full, 997f, 1000f))
    }

    @Test
    fun `given the full frame, when touching its middle, then the inside is grabbed`() {
        assertEquals(CropHandle.Inside, hit(full, 500f, 1000f))
    }

    @Test
    fun `given a frame, when touching just outside an edge, then the edge is still grabbed`() {
        assertEquals(CropHandle.Left, hit(inner, 170f, 1000f))
    }

    @Test
    fun `given a frame, when touching a point farther than the radius from it, then nothing is grabbed`() {
        assertNull(hit(inner, 20f, 1000f))
    }

    @Test
    fun `given a frame, when touching along an edge but within the radius of its corner, then the corner wins`() {
        assertEquals(CropHandle.TopLeft, hit(inner, 205f, 430f))
    }

    @Test
    fun `given a frame whose corners are less than a radius apart, when touching, then the nearest corner is grabbed`() {
        // Given
        val small = CropFrameUi(0.4f, 0.4f, 0.45f, 0.45f, 5, 5)

        // When / Then
        assertEquals(CropHandle.TopLeft, hit(small, 405f, 805f))
        assertEquals(CropHandle.BottomRight, hit(small, 445f, 895f))
    }

    @Test
    fun `given a wide frame, when touching its middle farther than the radius from every side, then the inside is grabbed`() {
        assertEquals(CropHandle.Inside, hit(inner, 500f, 1000f))
    }
}
