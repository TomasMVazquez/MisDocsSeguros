package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import com.applications.toms.misdocsseguros.feature.library.domain.model.Corner
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuadHitTestTest {

    private val quad = Quad(Corner(0.1f, 0.1f), Corner(0.9f, 0.1f), Corner(0.9f, 0.9f), Corner(0.1f, 0.9f))

    private fun hit(x: Float, y: Float) = cornerAt(quad, x, y, width = 1000f, height = 2000f, radius = 48f)

    @Test
    fun `given a quad, when touching near each corner, then that corner is grabbed`() {
        assertEquals(QuadCorner.TopLeft, hit(110f, 210f))
        assertEquals(QuadCorner.TopRight, hit(890f, 190f))
        assertEquals(QuadCorner.BottomRight, hit(900f, 1800f))
        assertEquals(QuadCorner.BottomLeft, hit(95f, 1790f))
    }

    @Test
    fun `given a quad, when touching the middle of the photo, then nothing is grabbed`() {
        assertNull(hit(500f, 1000f))
    }

    @Test
    fun `given a quad, when touching farther than the radius from every corner, then nothing is grabbed`() {
        assertNull(hit(100f, 300f))
    }

    @Test
    fun `given two corners both within reach, when touching, then the nearer one is grabbed`() {
        // Given corners 80 px apart
        val close = Quad(Corner(0.1f, 0.1f), Corner(0.18f, 0.1f), Corner(0.9f, 0.9f), Corner(0.1f, 0.9f))

        // When / Then
        assertEquals(QuadCorner.TopRight, cornerAt(close, 175f, 200f, width = 1000f, height = 2000f, radius = 48f))
        assertEquals(QuadCorner.TopLeft, cornerAt(close, 110f, 200f, width = 1000f, height = 2000f, radius = 48f))
    }

    @Test
    fun `given a corner on the photo border, when touching just outside the photo, then it is still grabbed`() {
        // Given
        val onBorder = Quad.FULL

        // When / Then
        assertEquals(QuadCorner.TopLeft, cornerAt(onBorder, -20f, -20f, width = 1000f, height = 2000f, radius = 48f))
    }
}
