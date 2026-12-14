package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.math.roundToInt

class QuadMathTest {

    private val quad = QuadMath.default()

    private fun assertCorner(expectedX: Float, expectedY: Float, actual: Corner) {
        assertEquals("x", expectedX, actual.x, EPSILON)
        assertEquals("y", expectedY, actual.y, EPSILON)
    }

    @Test
    fun `given a new scan, when asking for the starting quad, then it is the image inset by 5 percent`() {
        // Then
        assertCorner(0.05f, 0.05f, quad.topLeft)
        assertCorner(0.95f, 0.05f, quad.topRight)
        assertCorner(0.95f, 0.95f, quad.bottomRight)
        assertCorner(0.05f, 0.95f, quad.bottomLeft)
    }

    @Test
    fun `given the starting quad, when dragging the top left corner inwards, then only that corner moves`() {
        // When
        val result = QuadMath.drag(quad, QuadCorner.TopLeft, dx = 0.1f, dy = 0.2f)

        // Then
        assertCorner(0.15f, 0.25f, result.topLeft)
        assertEquals(quad.topRight, result.topRight)
        assertEquals(quad.bottomRight, result.bottomRight)
        assertEquals(quad.bottomLeft, result.bottomLeft)
    }

    @Test
    fun `given a corner, when dragging it beyond the image, then it stops at the image border`() {
        // When
        val result = QuadMath.drag(quad, QuadCorner.TopLeft, dx = -0.5f, dy = -0.5f)

        // Then
        assertCorner(0f, 0f, result.topLeft)
    }

    @Test
    fun `given the starting quad, when dragging the top left corner past the bottom right one, then the drag is not applied`() {
        // When
        val result = QuadMath.drag(quad, QuadCorner.TopLeft, dx = 0.95f, dy = 0.95f)

        // Then
        assertEquals(quad, result)
    }

    @Test
    fun `given a drag that would make the quad concave, when dragging, then the corner slides along the axis that keeps it convex`() {
        // When pulling the top right corner towards the middle of the diagonal
        val result = QuadMath.drag(quad, QuadCorner.TopRight, dx = -0.6f, dy = 0.6f)

        // Then
        assertCorner(0.35f, 0.05f, result.topRight)
    }

    @Test
    fun `given a drag that only breaks the quad along y, when dragging, then the x part is still applied`() {
        // Given the bottom left corner dragged left (fine) and far up past the top left corner (not fine)
        val result = QuadMath.drag(quad, QuadCorner.BottomLeft, dx = -0.04f, dy = -0.95f)

        // Then
        assertCorner(0.01f, 0.95f, result.bottomLeft)
    }

    @Test
    fun `given a corner, when dragging so a side gets shorter than 10 percent, then the drag is not applied`() {
        // When
        val result = QuadMath.drag(quad, QuadCorner.TopRight, dx = -0.85f, dy = 0f)

        // Then
        assertEquals(quad, result)
    }

    @Test
    fun `given a corner, when nudging it in each direction, then it moves 5 percent that way`() {
        // Then
        assertCorner(0.05f, 0.10f, QuadMath.nudge(quad, QuadCorner.TopLeft, NudgeDirection.Down).topLeft)
        assertCorner(0.10f, 0.05f, QuadMath.nudge(quad, QuadCorner.TopLeft, NudgeDirection.Right).topLeft)
        assertCorner(0.95f, 0.90f, QuadMath.nudge(quad, QuadCorner.BottomRight, NudgeDirection.Up).bottomRight)
        assertCorner(0.90f, 0.95f, QuadMath.nudge(quad, QuadCorner.BottomRight, NudgeDirection.Left).bottomRight)
    }

    @Test
    fun `given a corner on the image border, when nudging it outwards, then it stays on the border`() {
        // Given
        val onBorder = QuadMath.drag(quad, QuadCorner.TopLeft, dx = -1f, dy = -1f)

        // When
        val result = QuadMath.nudge(onBorder, QuadCorner.TopLeft, NudgeDirection.Up)

        // Then
        assertEquals(onBorder, result)
    }

    @Test
    fun `given the starting quad, when asking how much of the image it covers, then it is 90 percent in both axes`() {
        // Then
        assertEquals(90, QuadMath.coveragePercent(quad).first)
        assertEquals(90, QuadMath.coveragePercent(quad).second)
    }

    @Test
    fun `given the whole image quad, when asking if it is the whole image, then it is and the starting one is not`() {
        // Then
        assertTrue(Quad.FULL.isFull)
        assertTrue(!quad.isFull)
    }

    @Test
    fun `given a skewed quad, when asking the output size, then each axis takes the longer of its two sides in pixels`() {
        // Given a top of 600 px, a bottom of 900 px, a left of 400 px and a right of 500 px over a 1000 x 1000 image
        val skewed = Quad(Corner(0.2f, 0.1f), Corner(0.8f, 0.1f), Corner(0.95f, 0.6f), Corner(0.05f, 0.5f))
        val bottom = hypot(0.9f * 1000, 0.1f * 1000)
        val right = hypot(0.15f * 1000, 0.5f * 1000)
        val left = hypot(0.15f * 1000, 0.4f * 1000)

        // When
        val size = QuadMath.outputSize(skewed, imageWidth = 1000, imageHeight = 1000)

        // Then
        assertEquals(bottom.roundToInt(), size.width)
        assertEquals(maxOf(left, right).roundToInt(), size.height)
    }

    private companion object {
        const val EPSILON = 0.0001f
    }
}
