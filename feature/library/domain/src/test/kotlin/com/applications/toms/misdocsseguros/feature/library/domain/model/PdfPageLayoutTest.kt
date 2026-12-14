package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PdfPageLayoutTest {

    @Test
    fun `given an image with the A4 proportion, when fitting, then it fills the page`() {
        // When
        val placement = PdfPageLayout.fit(1190, 1684)

        // Then
        assertPlacement(Placement(0f, 0f, 595f, 842f), placement)
    }

    @Test
    fun `given a landscape image, when fitting, then it spans the width and is centred vertically`() {
        // When
        val placement = PdfPageLayout.fit(2000, 1000)

        // Then
        assertPlacement(Placement(0f, 272.25f, 595f, 297.5f), placement)
    }

    @Test
    fun `given a tall narrow image, when fitting, then it spans the height and is centred horizontally`() {
        // When
        val placement = PdfPageLayout.fit(500, 2000)

        // Then
        assertPlacement(Placement(192.25f, 0f, 210.5f, 842f), placement)
    }

    @Test
    fun `given an image smaller than the page, when fitting, then it is enlarged without distortion`() {
        // When
        val placement = PdfPageLayout.fit(100, 100)

        // Then
        assertPlacement(Placement(0f, 123.5f, 595f, 595f), placement)
    }

    @Test
    fun `given an image without pixels, when fitting, then it is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { PdfPageLayout.fit(0, 100) }
    }

    @Test
    fun `given an image within the maximum side, when choosing the sample size, then it is decoded whole`() {
        assertEquals(1, PdfPageLayout.sampleSizeFor(2339, 1000))
    }

    @Test
    fun `given a 12 megapixel photo, when choosing the sample size, then its long side ends up within the maximum`() {
        assertEquals(2, PdfPageLayout.sampleSizeFor(4000, 3000))
    }

    @Test
    fun `given a very large image, when choosing the sample size, then the factor is a power of two`() {
        assertEquals(8, PdfPageLayout.sampleSizeFor(9000, 12000))
    }

    private fun assertPlacement(expected: Placement, actual: Placement) {
        assertEquals(expected.left, actual.left, DELTA)
        assertEquals(expected.top, actual.top, DELTA)
        assertEquals(expected.width, actual.width, DELTA)
        assertEquals(expected.height, actual.height, DELTA)
    }

    private companion object {
        const val DELTA = 0.01f
    }
}
