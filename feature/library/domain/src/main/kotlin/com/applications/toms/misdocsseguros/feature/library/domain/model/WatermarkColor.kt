package com.applications.toms.misdocsseguros.feature.library.domain.model

/** The text colour, with the label background that keeps it readable over any document. */
enum class WatermarkColor(val rgb: Int, val backgroundArgb: Int) {
    WHITE(0xFFFFFF, WatermarkLayout.DARK_BACKGROUND_ARGB),
    BLACK(0x000000, WatermarkLayout.LIGHT_BACKGROUND_ARGB),
    RED(0xD32F2F, WatermarkLayout.LIGHT_BACKGROUND_ARGB),
    BLUE(0x1976D2, WatermarkLayout.LIGHT_BACKGROUND_ARGB),
    GREY(0x616161, WatermarkLayout.LIGHT_BACKGROUND_ARGB),
}
