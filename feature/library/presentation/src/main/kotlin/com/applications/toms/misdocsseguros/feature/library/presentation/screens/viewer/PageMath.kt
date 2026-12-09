package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

/** A page of the list as laid out on screen; [top] is relative to the start of the viewport. */
data class VisiblePage(val index: Int, val top: Int, val height: Int)

data class RenderSize(val width: Int, val height: Int)

const val MAX_RENDER_SIDE_PX = 2048

internal fun currentPageIndex(
    visiblePages: List<VisiblePage>,
    viewportHeight: Int,
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
): Int = TODO("TDD RED")

internal fun pdfRenderSize(
    pageWidth: Int,
    pageHeight: Int,
    targetWidth: Int,
    maxSide: Int = MAX_RENDER_SIDE_PX,
): RenderSize = TODO("TDD RED")
