package com.applications.toms.misdocsseguros.feature.library.presentation.image

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfPageMathTest {

    @Test
    fun `given an A4 page, when rendering it for a 1080 px wide screen, then it fills the width keeping its proportions`() {
        // Given
        val page = PageSize(595, 842)

        // When
        val size = pdfRenderSize(page.width, page.height, targetWidth = 1080)

        // Then
        assertEquals(PageSize(1080, 1528), size)
    }

    @Test
    fun `given a very tall page, when rendering it, then its longest side is capped at 2048 px`() {
        // Given
        val page = PageSize(600, 6000)

        // When
        val size = pdfRenderSize(page.width, page.height, targetWidth = 1080)

        // Then
        assertEquals(PageSize(205, 2048), size)
    }

    @Test
    fun `given a screen not measured yet, when rendering, then the bitmap is at least 1 px`() {
        // Given
        val page = PageSize(595, 842)

        // When
        val size = pdfRenderSize(page.width, page.height, targetWidth = 0)

        // Then
        assertEquals(PageSize(1, 1), size)
    }

    @Test
    fun `given a call that succeeds, when it runs, then its value is returned and nothing fails`() = runTest {
        // Given
        var failed = false

        // When
        val result = pdfCallOrNull(onFailed = { failed = true }) { 24 }

        // Then
        assertEquals(24, result)
        assertFalse(failed)
    }

    @Test
    fun `given a damaged or missing file, when the call throws, then it reports the failure`() = runTest {
        // Given
        val failures = listOf(IOException(), SecurityException(), IllegalStateException(), IllegalArgumentException())
        var reported = 0

        // When
        val results = failures.map { error -> pdfCallOrNull(onFailed = { reported++ }) { throw error } }

        // Then
        assertEquals(listOf(null, null, null, null), results)
        assertEquals(4, reported)
    }

    @Test
    fun `given a page that leaves the screen mid-render, when the call is cancelled, then it is not reported as a failure`() = runTest {
        // Given
        var failed = false

        // When
        val cancellation = runCatching { pdfCallOrNull<Int>(onFailed = { failed = true }) { throw CancellationException("left the list") } }

        // Then
        assertTrue(cancellation.exceptionOrNull() is CancellationException)
        assertFalse(failed)
    }
}
