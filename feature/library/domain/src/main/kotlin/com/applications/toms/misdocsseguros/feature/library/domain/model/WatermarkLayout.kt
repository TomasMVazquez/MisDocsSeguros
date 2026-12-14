package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A label placed on a page, in the page's own units. */
data class WatermarkBox(val fontSize: Float, val left: Float, val top: Float, val width: Float, val height: Float)

object WatermarkLayout {
    const val DEFAULT_X = 0.5f
    const val DEFAULT_Y = 0.5f
    const val DEFAULT_SIZE = 0.05f
    const val MIN_SIZE = 0.02f
    const val MAX_SIZE = 0.10f
    const val MOVE_STEP = 0.05f

    const val PADDING_X = 0.7f
    const val PADDING_Y = 0.3f
    const val LINE_HEIGHT = 1.2f
    const val CORNER_RADIUS = 0.4f
    const val BACKGROUND_ARGB = 0x8C505050.toInt()
    private const val MAX_LABEL_FRACTION = 0.96f
    const val TEXT_ARGB = 0xFFFFFFFF.toInt()

    fun clampSize(size: Float): Float = size.coerceIn(MIN_SIZE, MAX_SIZE)

    /** Keeps a label centre at least [halfExtent] away from both edges; a label wider than the page stays centred. */
    fun clampCenter(center: Float, halfExtent: Float): Float =
        if (halfExtent >= 0.5f) 0.5f else center.coerceIn(halfExtent, 1f - halfExtent)

    /**
     * [advancePerFontUnit] is the text width at a font size of 1. The same call places the label in the
     * preview and on the shared copy, so both agree whatever the page size.
     */
    fun box(pageWidth: Float, pageHeight: Float, watermark: Watermark, advancePerFontUnit: Float): WatermarkBox {
        val widthPerFontUnit = advancePerFontUnit + 2 * PADDING_X
        val fontSize = minOf(clampSize(watermark.size) * pageWidth, pageWidth * MAX_LABEL_FRACTION / widthPerFontUnit)
        val width = fontSize * widthPerFontUnit
        val height = fontSize * (LINE_HEIGHT + 2 * PADDING_Y)
        val centerX = clampCenter(watermark.x, width / pageWidth / 2f) * pageWidth
        val centerY = clampCenter(watermark.y, height / pageHeight / 2f) * pageHeight
        return WatermarkBox(fontSize, centerX - width / 2f, centerY - height / 2f, width, height)
    }
}
