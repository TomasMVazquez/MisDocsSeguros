package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

internal data class DragItemBounds(val index: Int, val offset: Int, val size: Int)

internal fun dragTargetIndex(items: List<DragItemBounds>, draggedIndex: Int, dragOffset: Float): Int = TODO("TDD RED")

internal fun neighbourShift(index: Int, draggedIndex: Int, targetIndex: Int, draggedSize: Int): Int = TODO("TDD RED")

internal fun edgeScrollDelta(
    draggedStart: Float,
    draggedEnd: Float,
    viewportStart: Int,
    viewportEnd: Int,
    edgeSize: Float,
    maxStep: Float,
): Float = TODO("TDD RED")
