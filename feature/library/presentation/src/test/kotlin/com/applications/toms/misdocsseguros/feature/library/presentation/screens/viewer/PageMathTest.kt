package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import org.junit.Assert.assertEquals
import org.junit.Test

class PageMathTest {

    private val viewportHeight = 2000

    @Test
    fun `given the list at its start, when two pages are visible, then the current page is the first`() {
        // Given
        val visible = listOf(VisiblePage(0, top = 0, height = 1500), VisiblePage(1, top = 1516, height = 1500))

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = false, canScrollForward = true)

        // Then
        assertEquals(0, current)
    }

    @Test
    fun `given the list in the middle, when a page crosses the centre of the screen, then it is the current page`() {
        // Given
        val visible = listOf(
            VisiblePage(4, top = -1200, height = 1500),
            VisiblePage(5, top = 316, height = 1500),
            VisiblePage(6, top = 1832, height = 1500),
        )

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = true, canScrollForward = true)

        // Then
        assertEquals(5, current)
    }

    @Test
    fun `given the list in the middle, when the centre falls in the gap between pages, then the page above is current`() {
        // Given
        val visible = listOf(VisiblePage(2, top = -500, height = 1500), VisiblePage(3, top = 1008, height = 1500))

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = true, canScrollForward = true)

        // Then
        assertEquals(2, current)
    }

    @Test
    fun `given the list at its end, when the last page is short, then the current page is the last`() {
        // Given
        val visible = listOf(VisiblePage(22, top = -300, height = 1500), VisiblePage(23, top = 1216, height = 784))

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = true, canScrollForward = false)

        // Then
        assertEquals(23, current)
    }

    @Test
    fun `given a list that cannot scroll, when every page fits, then the current page is the first`() {
        // Given
        val visible = listOf(VisiblePage(0, top = 0, height = 700), VisiblePage(1, top = 716, height = 700))

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = false, canScrollForward = false)

        // Then
        assertEquals(0, current)
    }

    @Test
    fun `given no page laid out yet, when asking for the current page, then it is the first`() {
        // Given
        val visible = emptyList<VisiblePage>()

        // When
        val current = currentPageIndex(visible, viewportHeight, canScrollBackward = false, canScrollForward = false)

        // Then
        assertEquals(0, current)
    }
}
