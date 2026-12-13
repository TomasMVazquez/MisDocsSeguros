package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A crop frame as fractions (0f..1f) of the already oriented photo, so it doesn't depend on any screen or pixel size. */
data class CropRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val isFull: Boolean get() = this == FULL

    companion object {
        val FULL = CropRect(0f, 0f, 1f, 1f)
        const val MIN_SIDE = 0.1f
    }
}

enum class CropHandle { TopLeft, Top, TopRight, Right, BottomRight, Bottom, BottomLeft, Left, Inside }

enum class CropEdge { Left, Top, Right, Bottom }
