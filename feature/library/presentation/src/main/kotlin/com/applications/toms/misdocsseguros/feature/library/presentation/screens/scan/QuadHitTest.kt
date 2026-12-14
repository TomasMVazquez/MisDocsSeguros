package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import kotlin.math.hypot

/**
 * The corner a touch at ([x], [y]) grabs, in pixels from the photo's top left corner, for a photo
 * of [width] x [height] px; null when no corner is within [radius]. The nearest wins when two overlap.
 */
internal fun cornerAt(quad: Quad, x: Float, y: Float, width: Float, height: Float, radius: Float): QuadCorner? =
    QuadCorner.entries
        .map { which -> which to quad.corner(which).let { hypot(x - it.x * width, y - it.y * height) } }
        .filter { it.second <= radius }
        .minByOrNull { it.second }
        ?.first
