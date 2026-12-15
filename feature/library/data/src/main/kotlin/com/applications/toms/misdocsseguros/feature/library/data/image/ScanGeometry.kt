package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.PixelSize
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import kotlin.math.max
import kotlin.math.roundToInt

internal object ScanGeometry {
    /** The smallest power of two that brings [longSide] within [maxLongSide], which is what `BitmapFactory` accepts as `inSampleSize`. */
    fun sampleSizeFor(longSide: Int, maxLongSide: Int): Int {
        var sample = 1
        while (longSide / sample > maxLongSide) sample *= 2
        return sample
    }

    fun capped(size: PixelSize, maxLongSide: Int): PixelSize {
        val longSide = max(size.width, size.height)
        if (longSide <= maxLongSide) return size
        val scale = maxLongSide.toFloat() / longSide
        return PixelSize(max(1, (size.width * scale).roundToInt()), max(1, (size.height * scale).roundToInt()))
    }

    /** x0, y0, x1, y1… of the quad's corners in a [width] x [height] image, the order `Matrix.setPolyToPoly` pairs with [destinationPoints]. */
    fun sourcePoints(quad: Quad, width: Int, height: Int): FloatArray =
        quad.corners.flatMap { listOf(it.x * width, it.y * height) }.toFloatArray()

    fun destinationPoints(size: PixelSize): FloatArray {
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        return floatArrayOf(0f, 0f, w, 0f, w, h, 0f, h)
    }
}
