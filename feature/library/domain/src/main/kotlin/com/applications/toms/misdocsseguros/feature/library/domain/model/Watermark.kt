package com.applications.toms.misdocsseguros.feature.library.domain.model

/**
 * The text already includes the date when the user asked for it. [x] and [y] are the centre of the
 * label and [size] its font size, all as fractions of the page, so one watermark fits pages of any size.
 * [rotation] is in degrees around that centre. [securityLayer] is the intensity of a grey layer over the
 * whole page, or null for none.
 */
data class Watermark(
    val text: String,
    val x: Float,
    val y: Float,
    val size: Float,
    val rotation: Float = WatermarkLayout.DEFAULT_ROTATION,
    val color: WatermarkColor = WatermarkColor.WHITE,
    val textOpacity: Float = WatermarkLayout.MAX_TEXT_OPACITY,
    val securityLayer: Float? = null,
)
