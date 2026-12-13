package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExifOrientationTest {

    private val upperLeftQuarter = CropRect(0f, 0f, 0.5f, 0.25f)

    private fun region(rect: CropRect, orientation: Int) = ExifOrientation.toRawRegion(rect, orientation, 4000, 3000)

    @Test
    fun `given an upright photo, when mapping a frame, then the pixels are the frame scaled to the photo`() {
        // When
        val result = region(CropRect(0.25f, 0.25f, 0.75f, 0.5f), ExifOrientation.NORMAL)

        // Then
        assertEquals(PixelRegion(1000, 750, 3000, 1500), result)
    }

    @Test
    fun `given an unknown orientation value, when mapping a frame, then it is treated as upright`() {
        // When
        val result = region(upperLeftQuarter, 0)

        // Then
        assertEquals(PixelRegion(0, 0, 2000, 750), result)
    }

    @Test
    fun `given a photo flipped horizontally, when mapping the upper left frame, then it comes from the upper right pixels`() {
        assertEquals(PixelRegion(2000, 0, 4000, 750), region(upperLeftQuarter, ExifOrientation.FLIP_HORIZONTAL))
    }

    @Test
    fun `given a photo turned 180 degrees, when mapping the upper left frame, then it comes from the lower right pixels`() {
        assertEquals(PixelRegion(2000, 2250, 4000, 3000), region(upperLeftQuarter, ExifOrientation.ROTATE_180))
    }

    @Test
    fun `given a photo flipped vertically, when mapping the upper left frame, then it comes from the lower left pixels`() {
        assertEquals(PixelRegion(0, 2250, 2000, 3000), region(upperLeftQuarter, ExifOrientation.FLIP_VERTICAL))
    }

    @Test
    fun `given a photo tagged transpose, when mapping the upper left frame, then width and height trade places`() {
        assertEquals(PixelRegion(0, 0, 1000, 1500), region(upperLeftQuarter, ExifOrientation.TRANSPOSE))
    }

    @Test
    fun `given a portrait photo held at 90 degrees, when mapping the upper left frame, then it comes from the lower left pixels`() {
        assertEquals(PixelRegion(0, 1500, 1000, 3000), region(upperLeftQuarter, ExifOrientation.ROTATE_90))
    }

    @Test
    fun `given a photo tagged transverse, when mapping the upper left frame, then it comes from the lower right pixels`() {
        assertEquals(PixelRegion(3000, 1500, 4000, 3000), region(upperLeftQuarter, ExifOrientation.TRANSVERSE))
    }

    @Test
    fun `given a portrait photo held at 270 degrees, when mapping the upper left frame, then it comes from the upper right pixels`() {
        assertEquals(PixelRegion(3000, 0, 4000, 1500), region(upperLeftQuarter, ExifOrientation.ROTATE_270))
    }

    @Test
    fun `given a frame thinner than a pixel, when mapping it, then it keeps at least one pixel inside the photo`() {
        // When
        val result = ExifOrientation.toRawRegion(CropRect(1f, 1f, 1f, 1f), ExifOrientation.NORMAL, 100, 50)

        // Then
        assertEquals(PixelRegion(99, 49, 100, 50), result)
    }

    @Test
    fun `given each orientation, when asking if axes swap, then only the four turned ones do`() {
        assertTrue(listOf(5, 6, 7, 8).all(ExifOrientation::swapsAxes))
        assertFalse(listOf(0, 1, 2, 3, 4).any(ExifOrientation::swapsAxes))
    }
}
