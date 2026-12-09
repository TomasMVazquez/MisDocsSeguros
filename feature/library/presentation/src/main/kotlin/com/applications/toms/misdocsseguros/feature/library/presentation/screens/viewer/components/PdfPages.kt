package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.Viewport
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.ZoomState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction

/** The zoom applies to the whole list, so any point of the screen can be zoomed and moved (review B3). */
@Composable
internal fun PdfPages(
    name: String,
    renderer: PdfPageRenderer,
    listState: LazyListState,
    onAction: (DocumentViewerUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Plain remember on purpose: after a rotation the pages are fitted again, as in HU-18.
    var zoom by remember { mutableStateOf(ZoomState()) }
    var viewport by remember { mutableStateOf(Viewport(0f, 0f)) }
    val currentOnAction by rememberUpdatedState(onAction)
    // Leaving while zoomed (rotation) must give the bars back.
    DisposableEffect(Unit) { onDispose { if (zoom.isZoomed) currentOnAction(DocumentViewerUiAction.OnPageZoomChanged(false)) } }
    // Disabling user scroll does not stop a fling already running; an empty scroll with a higher priority cancels it.
    LaunchedEffect(zoom.isZoomed) { if (zoom.isZoomed) listState.scroll(MutatePriority.UserInput) {} }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { viewport = Viewport(it.width.toFloat(), it.height.toFloat()) }
            // Gestures read untransformed coordinates, so they go before graphicsLayer.
            .zoomGestures(
                zoom = { zoom },
                viewport = { viewport },
                onZoomChange = { newZoom ->
                    val wasZoomed = zoom.isZoomed
                    zoom = newZoom
                    if (newZoom.isZoomed != wasZoomed) currentOnAction(DocumentViewerUiAction.OnPageZoomChanged(newZoom.isZoomed))
                },
                onTap = { currentOnAction(DocumentViewerUiAction.OnContentTap) },
            )
            .graphicsLayer {
                scaleX = zoom.scale
                scaleY = zoom.scale
                translationX = zoom.offsetX
                translationY = zoom.offsetY
            },
    ) {
        LazyColumn(
            state = listState,
            // While zoomed a one-finger drag moves the zoomed view, not the list.
            userScrollEnabled = !zoom.isZoomed,
            contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(renderer.pageSizes.size) { index ->
                PdfPage(
                    index = index,
                    name = name,
                    renderer = renderer,
                    onTap = { onAction(DocumentViewerUiAction.OnContentTap) },
                    onRenderFailed = { onAction(DocumentViewerUiAction.OnContentLoadFailed) },
                )
            }
        }
    }
}
