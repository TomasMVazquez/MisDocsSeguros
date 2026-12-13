package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect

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
    fun toRawRegion(rect: CropRect, orientation: Int, rawWidth: Int, rawHeight: Int): PixelRegion = TODO("TDD RED")
}
