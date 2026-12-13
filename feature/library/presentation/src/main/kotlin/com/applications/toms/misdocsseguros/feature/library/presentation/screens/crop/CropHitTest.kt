package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import kotlin.math.hypot

/**
 * The handle a touch at ([x], [y]) grabs, in pixels from the photo's top left corner, for a photo
 * of [width] x [height] px; null when it is outside the frame and farther than [radius] from it.
 * Corners win over edges and edges over the inside, so a small frame can still be enlarged.
 */
internal fun handleAt(frame: CropFrameUi, x: Float, y: Float, width: Float, height: Float, radius: Float): CropHandle? {
    val left = frame.left * width
    val top = frame.top * height
    val right = frame.right * width
    val bottom = frame.bottom * height

    fun distanceTo(x0: Float, y0: Float, x1: Float, y1: Float) = hypot(x - x.coerceIn(x0, x1), y - y.coerceIn(y0, y1))

    val corners = listOf(
        CropHandle.TopLeft to distanceTo(left, top, left, top),
        CropHandle.TopRight to distanceTo(right, top, right, top),
        CropHandle.BottomRight to distanceTo(right, bottom, right, bottom),
        CropHandle.BottomLeft to distanceTo(left, bottom, left, bottom),
    )
    nearestWithin(corners, radius)?.let { return it }
    val edges = listOf(
        CropHandle.Top to distanceTo(left, top, right, top),
        CropHandle.Bottom to distanceTo(left, bottom, right, bottom),
        CropHandle.Left to distanceTo(left, top, left, bottom),
        CropHandle.Right to distanceTo(right, top, right, bottom),
    )
    nearestWithin(edges, radius)?.let { return it }
    return CropHandle.Inside.takeIf { x in left..right && y in top..bottom }
}

private fun nearestWithin(candidates: List<Pair<CropHandle, Float>>, radius: Float): CropHandle? =
    candidates.filter { it.second <= radius }.minByOrNull { it.second }?.first
