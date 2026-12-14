package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.math.min

/** Where an image is drawn on the page, in PDF points. */
data class Placement(val left: Float, val top: Float, val width: Float, val height: Float)

object PdfPageLayout {
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    /** The whole image, undistorted and centred; the leftover is white margin. */
    fun fit(imageWidth: Int, imageHeight: Int): Placement {
        require(imageWidth > 0 && imageHeight > 0) { "Image must have pixels" }
        val scale = min(PAGE_WIDTH.toFloat() / imageWidth, PAGE_HEIGHT.toFloat() / imageHeight)
        val width = imageWidth * scale
        val height = imageHeight * scale
        return Placement((PAGE_WIDTH - width) / 2f, (PAGE_HEIGHT - height) / 2f, width, height)
    }
}
