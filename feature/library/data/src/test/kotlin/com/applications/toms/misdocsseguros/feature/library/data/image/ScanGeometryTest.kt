package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.Corner
import com.applications.toms.misdocsseguros.feature.library.domain.model.PixelSize
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class ScanGeometryTest {

    @Test
    fun `given a photo within the limit, when choosing the sample size, then it is decoded whole`() {
        assertEquals(1, ScanGeometry.sampleSizeFor(longSide = 3508, maxLongSide = 3508))
    }

    @Test
    fun `given a photo just over the limit, when choosing the sample size, then it is halved`() {
        assertEquals(2, ScanGeometry.sampleSizeFor(longSide = 4000, maxLongSide = 3508))
    }

    @Test
    fun `given a very large photo, when choosing the sample size, then the sample is the smallest power of two that fits`() {
        assertEquals(4, ScanGeometry.sampleSizeFor(longSide = 8000, maxLongSide = 3508))
    }

    @Test
    fun `given an output within the limit, when capping it, then it is unchanged`() {
        assertEquals(PixelSize(2000, 3000), ScanGeometry.capped(PixelSize(2000, 3000), maxLongSide = 3508))
    }

    @Test
    fun `given an output over the limit, when capping it, then the long side fits and the proportions stay`() {
        assertEquals(PixelSize(1754, 3508), ScanGeometry.capped(PixelSize(2000, 4000), maxLongSide = 3508))
    }

    @Test
    fun `given a quad, when asking for its source points, then they are its corners in pixels, clockwise from the top left`() {
        // Given
        val quad = Quad(Corner(0.1f, 0.2f), Corner(0.9f, 0.1f), Corner(1f, 1f), Corner(0f, 0.8f))

        // When
        val points = ScanGeometry.sourcePoints(quad, width = 1000, height = 2000)

        // Then
        assertArrayEquals(floatArrayOf(100f, 400f, 900f, 200f, 1000f, 2000f, 0f, 1600f), points, 0.01f)
    }

    @Test
    fun `given an output size, when asking for its destination points, then they are the rectangle's corners clockwise from the top left`() {
        // When
        val points = ScanGeometry.destinationPoints(PixelSize(600, 800))

        // Then
        assertArrayEquals(floatArrayOf(0f, 0f, 600f, 0f, 600f, 800f, 0f, 800f), points, 0f)
    }
}
