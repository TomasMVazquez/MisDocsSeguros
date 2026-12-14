package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A point as fractions (0f..1f) of the already oriented photo, so it doesn't depend on any screen or pixel size. */
data class Corner(val x: Float, val y: Float)

enum class QuadCorner { TopLeft, TopRight, BottomRight, BottomLeft }

enum class NudgeDirection { Up, Down, Left, Right }

data class PixelSize(val width: Int, val height: Int)

/** The four corners of a document seen in a photo, clockwise from the top left. */
data class Quad(val topLeft: Corner, val topRight: Corner, val bottomRight: Corner, val bottomLeft: Corner) {
    val corners: List<Corner> get() = listOf(topLeft, topRight, bottomRight, bottomLeft)

    val isFull: Boolean get() = this == FULL

    fun corner(which: QuadCorner): Corner = when (which) {
        QuadCorner.TopLeft -> topLeft
        QuadCorner.TopRight -> topRight
        QuadCorner.BottomRight -> bottomRight
        QuadCorner.BottomLeft -> bottomLeft
    }

    fun with(which: QuadCorner, corner: Corner): Quad = when (which) {
        QuadCorner.TopLeft -> copy(topLeft = corner)
        QuadCorner.TopRight -> copy(topRight = corner)
        QuadCorner.BottomRight -> copy(bottomRight = corner)
        QuadCorner.BottomLeft -> copy(bottomLeft = corner)
    }

    companion object {
        val FULL = Quad(Corner(0f, 0f), Corner(1f, 0f), Corner(1f, 1f), Corner(0f, 1f))
    }
}
