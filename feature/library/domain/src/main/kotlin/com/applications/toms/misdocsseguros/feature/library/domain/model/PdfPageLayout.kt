package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.math.min

/** Where an image is drawn on the page, in PDF points. */
data class Placement(val left: Float, val top: Float, val width: Float, val height: Float)

object PdfPageLayout {
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    /** A4 at 200 dpi: more pixels than this only make the PDF bigger. */
    const val MAX_IMAGE_SIDE = 2339

    /** The whole image, undistorted and centred; the leftover is white margin. */
    fun fit(imageWidth: Int, imageHeight: Int): Placement {
        require(imageWidth > 0 && imageHeight > 0) { "Image must have pixels" }
        val scale = min(PAGE_WIDTH.toFloat() / imageWidth, PAGE_HEIGHT.toFloat() / imageHeight)
        val width = imageWidth * scale
        val height = imageHeight * scale
        return Placement((PAGE_WIDTH - width) / 2f, (PAGE_HEIGHT - height) / 2f, width, height)
    }

    /** Power-of-two decode factor that brings the longer side down to [MAX_IMAGE_SIDE] at most. */
    fun sampleSizeFor(imageWidth: Int, imageHeight: Int): Int {
        var sample = 1
        while (maxOf(imageWidth, imageHeight) / sample > MAX_IMAGE_SIDE) sample *= 2
        return sample
    }
}
