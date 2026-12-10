package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.zIndex
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.CategoryDragState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.neighbourShift
import kotlinx.coroutines.delay

private const val SETTLE_TIMEOUT_MILLIS = 1_000L

@Composable
internal fun CategoriesList(
    state: CategoriesUiState,
    dragState: CategoryDragState,
    contentPadding: PaddingValues,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnAction by rememberUpdatedState(onAction)
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current
    val edgeSize = with(density) { MaterialTheme.sizes.dragEdgeScrollZone.toPx() }
    val maxStep = with(density) { MaterialTheme.sizes.dragEdgeScrollStep.toPx() }
    val elevation = with(density) { MaterialTheme.sizes.dragElevation.toPx() }

    LaunchedEffect(dragState.isDragging) {
        while (dragState.isDragging) {
            withFrameNanos { }
            dragState.scrollNearEdge(edgeSize, maxStep)
        }
    }
    val order = state.categories.map { it.id }
    LaunchedEffect(order) { dragState.settle() }
    LaunchedEffect(dragState.isSettling) {
        if (dragState.isSettling) {
            delay(SETTLE_TIMEOUT_MILLIS)
            dragState.settle()
        }
    }

    LazyColumn(
        state = dragState.listState,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + MaterialTheme.sizes.fabClearance,
        ),
    ) {
        itemsIndexed(state.categories, key = { _, category -> category.id }) { index, category ->
            val isDragged = dragState.draggedId == category.id
            val neighbourOffset by animateFloatAsState(
                targetValue = if (dragState.isDragging && !isDragged) {
                    neighbourShift(index, dragState.draggedIndex, dragState.targetIndex, dragState.draggedSize).toFloat()
                } else {
                    0f
                },
            )
            val dragHandle = if (state.canReorder) {
                Modifier.pointerInput(category.id) {
                    try {
                        detectDragGestures(
                            onDragStart = { dragState.start(category.id) },
                            onDrag = { change, amount ->
                                change.consume()
                                dragState.dragBy(amount.y)
                            },
                            onDragEnd = {
                                dragState.drop()?.let { move -> currentOnAction(CategoriesUiAction.OnCategoryMoved(move.id, move.toIndex)) }
                            },
                            onDragCancel = { dragState.cancel(category.id) },
                        )
                    } finally {
                        dragState.cancel(category.id)
                    }
                }
            } else {
                null
            }
            CategoryRow(
                category = category,
                isMenuOpen = category.id == state.menuCategoryId,
                onAction = onAction,
                dragHandleModifier = dragHandle,
                modifier = Modifier
                    .zIndex(if (isDragged) 1f else 0f)
                    .graphicsLayer {
                        translationY = if (isDragged) dragState.dragOffset else neighbourOffset
                        shadowElevation = if (isDragged) elevation else 0f
                    }
                    .then(if (isDragged) Modifier.background(MaterialTheme.colorScheme.surfaceVariant) else Modifier),
            )
        }
    }
}
