package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** A label placed on a page, in the page's own units. [left] and [top] are those of the label before it is turned. */
data class WatermarkBox(
    val fontSize: Float,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val rotation: Float = 0f,
) {
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
    val rotatedWidth: Float get() = width * abs(cos(radians)) + height * abs(sin(radians))
    val rotatedHeight: Float get() = width * abs(sin(radians)) + height * abs(cos(radians))

    private val radians: Float get() = Math.toRadians(rotation.toDouble()).toFloat()
}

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
    const val DARK_BACKGROUND_ARGB = 0x8C505050.toInt()
    const val LIGHT_BACKGROUND_ARGB = 0xB3F5F5F5.toInt()

    const val DEFAULT_ROTATION = 0f
    const val MIN_ROTATION = -90f
    const val MAX_ROTATION = 90f
    const val ROTATION_STEP = 5f

    const val MIN_TEXT_OPACITY = 0.2f
    const val MAX_TEXT_OPACITY = 1f

    const val MIN_SECURITY_LAYER = 0.1f
    const val MAX_SECURITY_LAYER = 0.5f
    const val DEFAULT_SECURITY_LAYER = 0.25f
    private const val SECURITY_LAYER_RGB = 0x404040
    private const val OPAQUE = 255
    private const val ALPHA_SHIFT = 24
    private const val MAX_LABEL_FRACTION = 0.96f

    fun clampSize(size: Float): Float = size.coerceIn(MIN_SIZE, MAX_SIZE)

    fun clampRotation(degrees: Float): Float = degrees.coerceIn(MIN_ROTATION, MAX_ROTATION)

    fun clampTextOpacity(opacity: Float): Float = opacity.coerceIn(MIN_TEXT_OPACITY, MAX_TEXT_OPACITY)

    fun clampSecurityLayer(intensity: Float): Float = intensity.coerceIn(MIN_SECURITY_LAYER, MAX_SECURITY_LAYER)

    fun textArgb(color: WatermarkColor, opacity: Float): Int = withAlpha(color.rgb, opacity)

    fun securityLayerArgb(intensity: Float): Int = withAlpha(SECURITY_LAYER_RGB, intensity)

    private fun withAlpha(rgb: Int, alpha: Float): Int = ((alpha * OPAQUE).roundToInt() shl ALPHA_SHIFT) or rgb

    /** Keeps a label centre at least [halfExtent] away from both edges; a label wider than the page stays centred. */
    fun clampCenter(center: Float, halfExtent: Float): Float =
        if (halfExtent >= 0.5f) 0.5f else center.coerceIn(halfExtent, 1f - halfExtent)

    /**
     * [advancePerFontUnit] is the text width at a font size of 1. The same call places the label in the
     * preview and on the shared copy, so both agree whatever the page size.
     */
    fun box(pageWidth: Float, pageHeight: Float, watermark: Watermark, advancePerFontUnit: Float): WatermarkBox {
        val widthPerFontUnit = advancePerFontUnit + 2 * PADDING_X
        val heightPerFontUnit = LINE_HEIGHT + 2 * PADDING_Y
        val unit = WatermarkBox(1f, 0f, 0f, widthPerFontUnit, heightPerFontUnit, watermark.rotation)
        val fontSize = minOf(
            clampSize(watermark.size) * pageWidth,
            pageWidth * MAX_LABEL_FRACTION / unit.rotatedWidth,
            pageHeight * MAX_LABEL_FRACTION / unit.rotatedHeight,
        )
        val width = fontSize * widthPerFontUnit
        val height = fontSize * heightPerFontUnit
        val halfX = fontSize * unit.rotatedWidth / pageWidth / 2f
        val halfY = fontSize * unit.rotatedHeight / pageHeight / 2f
        val centerX = clampCenter(watermark.x, halfX) * pageWidth
        val centerY = clampCenter(watermark.y, halfY) * pageHeight
        return WatermarkBox(fontSize, centerX - width / 2f, centerY - height / 2f, width, height, watermark.rotation)
    }
}
