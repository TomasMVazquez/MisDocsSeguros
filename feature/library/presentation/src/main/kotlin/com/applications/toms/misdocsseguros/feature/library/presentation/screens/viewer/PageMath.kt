package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import kotlin.math.roundToInt

/** A page of the list as laid out on screen; [top] is relative to the start of the viewport. */
data class VisiblePage(val index: Int, val top: Int, val height: Int)

data class RenderSize(val width: Int, val height: Int)

const val MAX_RENDER_SIDE_PX = 2048

internal fun currentPageIndex(
    visiblePages: List<VisiblePage>,
    viewportHeight: Int,
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
): Int {
    if (visiblePages.isEmpty()) return 0
    if (!canScrollBackward) return visiblePages.first().index
    // A short last page may never reach the centre, so the end of the list must count as that page.
    if (!canScrollForward) return visiblePages.last().index
    val centre = viewportHeight / 2
    return (visiblePages.lastOrNull { it.top <= centre } ?: visiblePages.first()).index
}

internal fun pdfRenderSize(
    pageWidth: Int,
    pageHeight: Int,
    targetWidth: Int,
    maxSide: Int = MAX_RENDER_SIDE_PX,
): RenderSize {
    val scale = minOf(
        targetWidth.toFloat() / pageWidth,
        maxSide.toFloat() / pageWidth,
        maxSide.toFloat() / pageHeight,
    )
    return RenderSize(
        width = (pageWidth * scale).roundToInt().coerceAtLeast(1),
        height = (pageHeight * scale).roundToInt().coerceAtLeast(1),
    )
}
