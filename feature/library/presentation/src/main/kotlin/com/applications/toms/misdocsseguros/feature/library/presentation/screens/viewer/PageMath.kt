package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

/** A page of the list as laid out on screen; [top] is relative to the start of the viewport. */
data class VisiblePage(val index: Int, val top: Int, val height: Int)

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
