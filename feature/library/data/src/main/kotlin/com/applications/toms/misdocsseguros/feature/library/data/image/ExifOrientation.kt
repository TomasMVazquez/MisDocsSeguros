package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import kotlin.math.roundToInt

internal data class PixelRegion(val left: Int, val top: Int, val right: Int, val bottom: Int)

/** Camera photos store their pixels as the sensor saw them and only tag how to turn them upright. */
internal object ExifOrientation {
    const val NORMAL = 1
    const val FLIP_HORIZONTAL = 2
    const val ROTATE_180 = 3
    const val FLIP_VERTICAL = 4
    const val TRANSPOSE = 5
    const val ROTATE_90 = 6
    const val TRANSVERSE = 7
    const val ROTATE_270 = 8

    fun swapsAxes(orientation: Int): Boolean =
        orientation == TRANSPOSE || orientation == ROTATE_90 || orientation == TRANSVERSE || orientation == ROTATE_270

    /** Where [rect], drawn on the upright photo, sits in the stored pixels of [rawWidth] x [rawHeight]. */
    fun toRawRegion(rect: CropRect, orientation: Int, rawWidth: Int, rawHeight: Int): PixelRegion {
        val (x0, y0, x1, y1) = when (orientation) {
            FLIP_HORIZONTAL -> listOf(1 - rect.right, rect.top, 1 - rect.left, rect.bottom)
            ROTATE_180 -> listOf(1 - rect.right, 1 - rect.bottom, 1 - rect.left, 1 - rect.top)
            FLIP_VERTICAL -> listOf(rect.left, 1 - rect.bottom, rect.right, 1 - rect.top)
            TRANSPOSE -> listOf(rect.top, rect.left, rect.bottom, rect.right)
            ROTATE_90 -> listOf(rect.top, 1 - rect.right, rect.bottom, 1 - rect.left)
            TRANSVERSE -> listOf(1 - rect.bottom, 1 - rect.right, 1 - rect.top, 1 - rect.left)
            ROTATE_270 -> listOf(1 - rect.bottom, rect.left, 1 - rect.top, rect.right)
            else -> listOf(rect.left, rect.top, rect.right, rect.bottom)
        }
        val left = (x0 * rawWidth).roundToInt().coerceIn(0, rawWidth - 1)
        val top = (y0 * rawHeight).roundToInt().coerceIn(0, rawHeight - 1)
        return PixelRegion(
            left = left,
            top = top,
            right = (x1 * rawWidth).roundToInt().coerceIn(left + 1, rawWidth),
            bottom = (y1 * rawHeight).roundToInt().coerceIn(top + 1, rawHeight),
        )
    }
}
