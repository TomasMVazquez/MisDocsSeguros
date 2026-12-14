package com.applications.toms.misdocsseguros.feature.library.domain.model

/**
 * The text already includes the date when the user asked for it. [x] and [y] are the centre of the
 * label and [size] its font size, all as fractions of the page, so one watermark fits pages of any size.
 */
data class Watermark(val text: String, val x: Float, val y: Float, val size: Float)
