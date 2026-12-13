package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CropMathTest {

    private val frame = CropRect(0.2f, 0.2f, 0.8f, 0.8f)

    private fun assertRect(expected: CropRect, actual: CropRect) {
        assertEquals("left", expected.left, actual.left, EPSILON)
        assertEquals("top", expected.top, actual.top, EPSILON)
        assertEquals("right", expected.right, actual.right, EPSILON)
        assertEquals("bottom", expected.bottom, actual.bottom, EPSILON)
    }

    @Test
    fun `given the full frame, when asking if it is full, then it is and a smaller one is not`() {
        // Given
        val smaller = CropRect(0f, 0f, 1f, 0.9f)

        // When / Then
        assertTrue(CropRect.FULL.isFull)
        assertFalse(smaller.isFull)
    }

    @Test
    fun `given a frame that differs from the full one only by rounding error, when asking if it is full, then it is`() {
        // Given
        val frame = CropRect(0.00001f, 0f, 1f, 0.99999f)

        // When / Then
        assertTrue(frame.isFull)
    }

    @Test
    fun `given a frame, when dragging the top left corner, then only the left and top edges move`() {
        // When
        val result = CropMath.drag(frame, CropHandle.TopLeft, 0.1f, -0.05f)

        // Then
        assertRect(CropRect(0.3f, 0.15f, 0.8f, 0.8f), result)
    }

    @Test
    fun `given a frame, when dragging the right edge, then only the right edge moves and the vertical part of the gesture is ignored`() {
        // When
        val result = CropMath.drag(frame, CropHandle.Right, 0.1f, 0.3f)

        // Then
        assertRect(CropRect(0.2f, 0.2f, 0.9f, 0.8f), result)
    }

    @Test
    fun `given a frame, when dragging the bottom edge, then only the bottom edge moves and the horizontal part of the gesture is ignored`() {
        // When
        val result = CropMath.drag(frame, CropHandle.Bottom, 0.3f, -0.1f)

        // Then
        assertRect(CropRect(0.2f, 0.2f, 0.8f, 0.7f), result)
    }

    @Test
    fun `given a frame, when dragging the inside, then it moves keeping its size`() {
        // When
        val result = CropMath.drag(frame, CropHandle.Inside, 0.1f, -0.1f)

        // Then
        assertRect(CropRect(0.3f, 0.1f, 0.9f, 0.7f), result)
    }

    @Test
    fun `given a frame, when dragging the inside past the photo, then it stops at the border without shrinking`() {
        // When
        val result = CropMath.drag(frame, CropHandle.Inside, 0.9f, 0.9f)

        // Then
        assertRect(CropRect(0.4f, 0.4f, 1f, 1f), result)
    }

    @Test
    fun `given a frame, when dragging a corner outside the photo, then the edges stop at the photo border`() {
        // When
        val result = CropMath.drag(frame, CropHandle.TopLeft, -0.9f, -0.9f)

        // Then
        assertRect(CropRect(0f, 0f, 0.8f, 0.8f), result)
    }

    @Test
    fun `given a frame, when dragging the left edge past the right one, then it stops leaving the minimum width`() {
        // When
        val result = CropMath.drag(frame, CropHandle.Left, 0.9f, 0f)

        // Then
        assertRect(CropRect(0.7f, 0.2f, 0.8f, 0.8f), result)
    }

    @Test
    fun `given a frame, when dragging the bottom right corner up and left past the minimum, then both sides keep the minimum`() {
        // When
        val result = CropMath.drag(frame, CropHandle.BottomRight, -0.9f, -0.9f)

        // Then
        assertRect(CropRect(0.2f, 0.2f, 0.3f, 0.3f), result)
    }

    @Test
    fun `given the full frame, when nudging the left edge inwards, then it moves one step`() {
        // When
        val result = CropMath.nudge(CropRect.FULL, CropEdge.Left, -CropMath.NUDGE_STEP)

        // Then
        assertRect(CropRect(0.05f, 0f, 1f, 1f), result)
    }

    @Test
    fun `given a frame, when nudging the right edge outwards, then it moves one step away from the centre`() {
        // When
        val result = CropMath.nudge(frame, CropEdge.Right, CropMath.NUDGE_STEP)

        // Then
        assertRect(CropRect(0.2f, 0.2f, 0.85f, 0.8f), result)
    }

    @Test
    fun `given a frame, when nudging the top edge outwards, then it moves up one step`() {
        // When
        val result = CropMath.nudge(frame, CropEdge.Top, CropMath.NUDGE_STEP)

        // Then
        assertRect(CropRect(0.2f, 0.15f, 0.8f, 0.8f), result)
    }

    @Test
    fun `given a frame, when nudging the bottom edge inwards, then it moves up one step`() {
        // When
        val result = CropMath.nudge(frame, CropEdge.Bottom, -CropMath.NUDGE_STEP)

        // Then
        assertRect(CropRect(0.2f, 0.2f, 0.8f, 0.75f), result)
    }

    @Test
    fun `given the full frame, when nudging an edge outwards, then it stays at the photo border`() {
        // When
        val result = CropMath.nudge(CropRect.FULL, CropEdge.Right, CropMath.NUDGE_STEP)

        // Then
        assertRect(CropRect.FULL, result)
    }

    @Test
    fun `given a frame at the minimum width, when nudging an edge inwards, then it doesn't get smaller`() {
        // Given
        val narrow = CropRect(0.2f, 0.2f, 0.3f, 0.8f)

        // When
        val result = CropMath.nudge(narrow, CropEdge.Left, -CropMath.NUDGE_STEP)

        // Then
        assertRect(narrow, result)
    }

    private companion object {
        const val EPSILON = 0.0001f
    }
}
