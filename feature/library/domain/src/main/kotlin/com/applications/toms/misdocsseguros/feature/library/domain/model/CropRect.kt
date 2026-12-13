package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A crop frame as fractions (0f..1f) of the already oriented photo, so it doesn't depend on any screen or pixel size. */
data class CropRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val isFull: Boolean get() = left <= FULL_TOLERANCE && top <= FULL_TOLERANCE && right >= 1f - FULL_TOLERANCE && bottom >= 1f - FULL_TOLERANCE

    companion object {
        val FULL = CropRect(0f, 0f, 1f, 1f)
        const val MIN_SIDE = 0.1f
        private const val FULL_TOLERANCE = 0.0001f
    }
}

enum class CropHandle { TopLeft, Top, TopRight, Right, BottomRight, Bottom, BottomLeft, Left, Inside }

enum class CropEdge { Left, Top, Right, Bottom }
