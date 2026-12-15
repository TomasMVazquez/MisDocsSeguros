package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DragReorderMathTest {

    private val rows = listOf(
        DragItemBounds(index = 0, offset = 0, size = 100),
        DragItemBounds(index = 1, offset = 100, size = 100),
        DragItemBounds(index = 2, offset = 200, size = 100),
        DragItemBounds(index = 3, offset = 300, size = 100),
    )

    @Test
    fun `given a row not moved, when finding its target, then it stays at its own index`() {
        // Given
        val dragOffset = 0f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 1, dragOffset = dragOffset)

        // Then
        assertEquals(1, target)
    }

    @Test
    fun `given a row dragged down past the middle of the next one, when finding its target, then it takes that index`() {
        // Given
        val dragOffset = 60f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 1, dragOffset = dragOffset)

        // Then
        assertEquals(2, target)
    }

    @Test
    fun `given a row dragged down less than half a row, when finding its target, then it keeps its index`() {
        // Given
        val dragOffset = 40f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 1, dragOffset = dragOffset)

        // Then
        assertEquals(1, target)
    }

    @Test
    fun `given a row dragged up past the middle of the previous one, when finding its target, then it takes that index`() {
        // Given
        val dragOffset = -60f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 2, dragOffset = dragOffset)

        // Then
        assertEquals(1, target)
    }

    @Test
    fun `given a row dragged several rows down, when finding its target, then it takes the row under its centre`() {
        // Given
        val dragOffset = 250f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 0, dragOffset = dragOffset)

        // Then
        assertEquals(3, target)
    }

    @Test
    fun `given a row dragged above the first row, when finding its target, then it takes the first index`() {
        // Given
        val dragOffset = -900f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 2, dragOffset = dragOffset)

        // Then
        assertEquals(0, target)
    }

    @Test
    fun `given a row dragged below the last row, when finding its target, then it takes the last index`() {
        // Given
        val dragOffset = 900f

        // When
        val target = dragTargetIndex(rows, draggedIndex = 1, dragOffset = dragOffset)

        // Then
        assertEquals(3, target)
    }

    @Test
    fun `given rows of different height, when dragging down, then the target follows the row that holds the centre`() {
        // Given
        val tall = listOf(
            DragItemBounds(0, offset = 0, size = 80),
            DragItemBounds(1, offset = 80, size = 160),
            DragItemBounds(2, offset = 240, size = 80),
        )

        // When
        val target = dragTargetIndex(tall, draggedIndex = 0, dragOffset = 100f)

        // Then
        assertEquals(1, target)
    }

    @Test
    fun `given the dragged row is not among the visible ones, when finding its target, then it keeps its index`() {
        // Given
        val dragged = 9

        // When
        val target = dragTargetIndex(rows, draggedIndex = dragged, dragOffset = 120f)

        // Then
        assertEquals(dragged, target)
    }

    @Test
    fun `given a row dragged down, when computing the shift of the rows it passes, then they move up by its size`() {
        // Given
        val dragged = 0
        val target = 2

        // When
        val shifts = (0..3).map { neighbourShift(it, dragged, target, draggedSize = 100) }

        // Then
        assertEquals(listOf(0, -100, -100, 0), shifts)
    }

    @Test
    fun `given a row dragged up, when computing the shift of the rows it passes, then they move down by its size`() {
        // Given
        val dragged = 3
        val target = 1

        // When
        val shifts = (0..3).map { neighbourShift(it, dragged, target, draggedSize = 100) }

        // Then
        assertEquals(listOf(0, 100, 100, 0), shifts)
    }

    @Test
    fun `given a row that has not changed place, when computing the shift, then no row moves`() {
        // Given
        val dragged = 2

        // When
        val shifts = (0..3).map { neighbourShift(it, dragged, targetIndex = dragged, draggedSize = 100) }

        // Then
        assertEquals(listOf(0, 0, 0, 0), shifts)
    }

    @Test
    fun `given a row well inside the viewport, when computing the edge scroll, then the list does not scroll`() {
        // Given
        val start = 500f
        val end = 600f

        // When
        val delta = edgeScrollDelta(start, end, viewportStart = 0, viewportEnd = 1_000, edgeSize = 100f, maxStep = 20f)

        // Then
        assertEquals(0f, delta, 0f)
    }

    @Test
    fun `given a row touching the top edge zone, when computing the edge scroll, then the list scrolls up`() {
        // Given
        val start = 50f
        val end = 150f

        // When
        val delta = edgeScrollDelta(start, end, viewportStart = 0, viewportEnd = 1_000, edgeSize = 100f, maxStep = 20f)

        // Then
        assertEquals(-10f, delta, 0.001f)
    }

    @Test
    fun `given a row touching the bottom edge zone, when computing the edge scroll, then the list scrolls down`() {
        // Given
        val start = 850f
        val end = 950f

        // When
        val delta = edgeScrollDelta(start, end, viewportStart = 0, viewportEnd = 1_000, edgeSize = 100f, maxStep = 20f)

        // Then
        assertEquals(10f, delta, 0.001f)
    }

    @Test
    fun `given a row beyond the edge, when computing the edge scroll, then the step never exceeds the maximum`() {
        // Given
        val start = -300f
        val end = -200f

        // When
        val delta = edgeScrollDelta(start, end, viewportStart = 0, viewportEnd = 1_000, edgeSize = 100f, maxStep = 20f)

        // Then
        assertEquals(-20f, delta, 0.001f)
        assertTrue(delta >= -20f)
    }
}
