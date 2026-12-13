package com.applications.toms.misdocsseguros.feature.library.domain.model

object CropMath {
    const val NUDGE_STEP = 0.05f

    /** [dx] and [dy] are fractions of the photo's width and height. */
    fun drag(rect: CropRect, handle: CropHandle, dx: Float, dy: Float): CropRect = when (handle) {
        CropHandle.Inside -> move(rect, dx, dy)
        else -> {
            val movesLeft = handle in LEFT_HANDLES
            val movesRight = handle in RIGHT_HANDLES
            val movesTop = handle in TOP_HANDLES
            val movesBottom = handle in BOTTOM_HANDLES
            rect.copy(
                left = if (movesLeft) (rect.left + dx).coerceIn(0f, rect.right - CropRect.MIN_SIDE) else rect.left,
                right = if (movesRight) (rect.right + dx).coerceIn(rect.left + CropRect.MIN_SIDE, 1f) else rect.right,
                top = if (movesTop) (rect.top + dy).coerceIn(0f, rect.bottom - CropRect.MIN_SIDE) else rect.top,
                bottom = if (movesBottom) (rect.bottom + dy).coerceIn(rect.top + CropRect.MIN_SIDE, 1f) else rect.bottom,
            )
        }
    }

    /** A positive [delta] moves the edge away from the centre (the frame grows), a negative one towards it. */
    fun nudge(rect: CropRect, edge: CropEdge, delta: Float): CropRect = when (edge) {
        CropEdge.Left -> drag(rect, CropHandle.Left, -delta, 0f)
        CropEdge.Right -> drag(rect, CropHandle.Right, delta, 0f)
        CropEdge.Top -> drag(rect, CropHandle.Top, 0f, -delta)
        CropEdge.Bottom -> drag(rect, CropHandle.Bottom, 0f, delta)
    }

    private fun move(rect: CropRect, dx: Float, dy: Float): CropRect {
        val shiftX = dx.coerceIn(-rect.left, 1f - rect.right)
        val shiftY = dy.coerceIn(-rect.top, 1f - rect.bottom)
        return CropRect(rect.left + shiftX, rect.top + shiftY, rect.right + shiftX, rect.bottom + shiftY)
    }

    private val LEFT_HANDLES = setOf(CropHandle.TopLeft, CropHandle.Left, CropHandle.BottomLeft)
    private val RIGHT_HANDLES = setOf(CropHandle.TopRight, CropHandle.Right, CropHandle.BottomRight)
    private val TOP_HANDLES = setOf(CropHandle.TopLeft, CropHandle.Top, CropHandle.TopRight)
    private val BOTTOM_HANDLES = setOf(CropHandle.BottomLeft, CropHandle.Bottom, CropHandle.BottomRight)
}
