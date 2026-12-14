package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

object QuadMath {
    const val NUDGE_STEP = 0.05f
    const val MIN_SIDE = 0.1f
    private const val DEFAULT_INSET = 0.05f
    private const val TOLERANCE = 0.0001f

    fun default(): Quad = Quad(
        Corner(DEFAULT_INSET, DEFAULT_INSET),
        Corner(1f - DEFAULT_INSET, DEFAULT_INSET),
        Corner(1f - DEFAULT_INSET, 1f - DEFAULT_INSET),
        Corner(DEFAULT_INSET, 1f - DEFAULT_INSET),
    )

    /**
     * [dx] and [dy] are fractions of the photo's width and height. A move that would make the quad
     * concave or a side too short is not applied; then each axis is tried alone, so a finger
     * pushing against a limit still slides the corner along it.
     */
    fun drag(quad: Quad, which: QuadCorner, dx: Float, dy: Float): Quad {
        val from = quad.corner(which)
        return listOf(dx to dy, dx to 0f, 0f to dy)
            .map { (stepX, stepY) -> quad.with(which, Corner((from.x + stepX).coerceIn(0f, 1f), (from.y + stepY).coerceIn(0f, 1f))) }
            .firstOrNull { it != quad && it.isValid() }
            ?: quad
    }

    fun nudge(quad: Quad, which: QuadCorner, direction: NudgeDirection): Quad = when (direction) {
        NudgeDirection.Up -> drag(quad, which, 0f, -NUDGE_STEP)
        NudgeDirection.Down -> drag(quad, which, 0f, NUDGE_STEP)
        NudgeDirection.Left -> drag(quad, which, -NUDGE_STEP, 0f)
        NudgeDirection.Right -> drag(quad, which, NUDGE_STEP, 0f)
    }

    /** Width and height, in percent, of the box that holds the quad. */
    fun coveragePercent(quad: Quad): Pair<Int, Int> {
        val xs = quad.corners.map { it.x }
        val ys = quad.corners.map { it.y }
        return ((xs.max() - xs.min()) * 100).roundToInt() to ((ys.max() - ys.min()) * 100).roundToInt()
    }

    /** The rectangle the quad is straightened into: each axis keeps the longer of its two sides, so nothing is squeezed. */
    fun outputSize(quad: Quad, imageWidth: Int, imageHeight: Int): PixelSize {
        fun length(a: Corner, b: Corner) = hypot((a.x - b.x) * imageWidth, (a.y - b.y) * imageHeight)
        val width = max(length(quad.topLeft, quad.topRight), length(quad.bottomLeft, quad.bottomRight))
        val height = max(length(quad.topLeft, quad.bottomLeft), length(quad.topRight, quad.bottomRight))
        return PixelSize(max(1, width.roundToInt()), max(1, height.roundToInt()))
    }

    private fun Quad.isValid(): Boolean {
        val ring = corners
        val convex = ring.indices.all { i ->
            val a = ring[i]
            val b = ring[(i + 1) % ring.size]
            val c = ring[(i + 2) % ring.size]
            (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x) > 0f
        }
        val longEnough = ring.indices.all { i ->
            val a = ring[i]
            val b = ring[(i + 1) % ring.size]
            hypot(a.x - b.x, a.y - b.y) >= MIN_SIDE - TOLERANCE
        }
        return convex && longEnough
    }

}
