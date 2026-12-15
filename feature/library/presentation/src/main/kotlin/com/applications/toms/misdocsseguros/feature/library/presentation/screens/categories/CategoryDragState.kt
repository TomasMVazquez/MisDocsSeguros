package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

internal data class CategoryMove(val id: Long, val toIndex: Int)

@Stable
class CategoryDragState(val listState: LazyListState, private val haptics: HapticFeedback) {
    var draggedId by mutableStateOf<Long?>(null)
        private set
    var dragOffset by mutableFloatStateOf(0f)
        private set
    var draggedIndex by mutableIntStateOf(NO_INDEX)
        private set
    var targetIndex by mutableIntStateOf(NO_INDEX)
        private set
    var draggedSize by mutableIntStateOf(0)
        private set
    var isSettling by mutableStateOf(false)
        private set

    val isDragging: Boolean get() = draggedId != null

    internal fun start(id: Long) {
        if (isDragging) return
        val item = visibleItems().firstOrNull { it.key == id } ?: return
        draggedId = id
        draggedIndex = item.index
        targetIndex = item.index
        draggedSize = item.size
        dragOffset = 0f
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    internal fun dragBy(delta: Float) {
        if (!isDragging || isSettling) return
        dragOffset += delta
        updateTarget()
    }

    internal fun scrollNearEdge(edgeSize: Float, maxStep: Float): Float {
        val id = draggedId ?: return 0f
        if (isSettling) return 0f
        val item = visibleItems().firstOrNull { it.key == id } ?: return 0f
        val start = item.offset + dragOffset
        val layout = listState.layoutInfo
        val delta = edgeScrollDelta(start, start + item.size, layout.viewportStartOffset, layout.viewportEndOffset, edgeSize, maxStep)
        if (delta == 0f) return 0f
        val scrolled = listState.dispatchRawDelta(delta)
        dragOffset += scrolled
        updateTarget()
        return scrolled
    }

    /** Keeps the row where it was dropped until the new order reaches the list, so it does not jump back. */
    internal fun drop(): CategoryMove? {
        val id = draggedId ?: return null
        if (targetIndex == draggedIndex) {
            reset()
            return null
        }
        isSettling = true
        return CategoryMove(id, targetIndex)
    }

    internal fun cancel(id: Long) {
        if (draggedId == id && !isSettling) reset()
    }

    internal fun settle() {
        if (isSettling) reset()
    }

    private fun updateTarget() {
        val bounds = visibleItems().map { DragItemBounds(it.index, it.offset, it.size) }
        targetIndex = dragTargetIndex(bounds, draggedIndex, dragOffset)
    }

    private fun visibleItems() = listState.layoutInfo.visibleItemsInfo

    private fun reset() {
        draggedId = null
        draggedIndex = NO_INDEX
        targetIndex = NO_INDEX
        draggedSize = 0
        dragOffset = 0f
        isSettling = false
    }

    private companion object {
        const val NO_INDEX = -1
    }
}

@Composable
fun rememberCategoryDragState(
    listState: LazyListState = rememberLazyListState(),
    haptics: HapticFeedback = LocalHapticFeedback.current,
): CategoryDragState = remember(listState, haptics) { CategoryDragState(listState, haptics) }
