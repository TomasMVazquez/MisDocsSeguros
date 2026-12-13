package com.applications.toms.misdocsseguros.feature.library.domain.model

object CropMath {
    const val NUDGE_STEP = 0.05f

    /** [dx] and [dy] are fractions of the photo's width and height. */
    fun drag(rect: CropRect, handle: CropHandle, dx: Float, dy: Float): CropRect = TODO("TDD RED")

    /** A positive [delta] moves the edge away from the centre (the frame grows), a negative one towards it. */
    fun nudge(rect: CropRect, edge: CropEdge, delta: Float): CropRect = TODO("TDD RED")
}
