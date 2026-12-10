package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

internal data class DragItemBounds(val index: Int, val offset: Int, val size: Int)

internal fun dragTargetIndex(items: List<DragItemBounds>, draggedIndex: Int, dragOffset: Float): Int {
    val dragged = items.firstOrNull { it.index == draggedIndex } ?: return draggedIndex
    val centre = dragged.offset + dragged.size / 2f + dragOffset
    return when {
        centre < items.first().offset -> items.first().index
        centre >= items.last().offset + items.last().size -> items.last().index
        else -> items.first { centre < it.offset + it.size }.index
    }
}

internal fun neighbourShift(index: Int, draggedIndex: Int, targetIndex: Int, draggedSize: Int): Int = when {
    index in draggedIndex + 1..targetIndex -> -draggedSize
    index in targetIndex until draggedIndex -> draggedSize
    else -> 0
}

internal fun edgeScrollDelta(
    draggedStart: Float,
    draggedEnd: Float,
    viewportStart: Int,
    viewportEnd: Int,
    edgeSize: Float,
    maxStep: Float,
): Float {
    val intoTopEdge = viewportStart + edgeSize - draggedStart
    val intoBottomEdge = draggedEnd - (viewportEnd - edgeSize)
    return when {
        intoTopEdge > 0f -> -maxStep * (intoTopEdge / edgeSize).coerceAtMost(1f)
        intoBottomEdge > 0f -> maxStep * (intoBottomEdge / edgeSize).coerceAtMost(1f)
        else -> 0f
    }
}
