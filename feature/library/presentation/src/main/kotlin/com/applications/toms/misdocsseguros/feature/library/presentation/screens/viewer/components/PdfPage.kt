package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageSize
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.Viewport
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.ZoomState
import java.io.IOException

@Composable
internal fun PdfPage(
    index: Int,
    pageCount: Int,
    pageSize: PdfPageSize,
    name: String,
    renderer: PdfPageRenderer,
    onTap: () -> Unit,
    onZoomChange: (isZoomed: Boolean) -> Unit,
    onRenderFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Plain remember on purpose: the zoom resets when the page leaves the screen or the phone rotates.
    var zoom by remember { mutableStateOf(ZoomState()) }
    var slot by remember { mutableStateOf(Viewport(0f, 0f)) }
    var widthPx by remember { mutableIntStateOf(0) }
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnZoomChange by rememberUpdatedState(onZoomChange)
    val currentOnRenderFailed by rememberUpdatedState(onRenderFailed)

    // Drawn only while the page is in the list's composition and dropped when it leaves (AC3).
    val bitmap by produceState<ImageBitmap?>(initialValue = null, renderer, index, widthPx) {
        if (widthPx == 0) return@produceState
        value = try {
            renderer.render(index, widthPx).asImageBitmap()
        } catch (e: IOException) {
            currentOnRenderFailed()
            null
        } catch (e: IllegalStateException) {
            currentOnRenderFailed()
            null
        }
    }
    // A zoomed page that leaves (rotation) must give the bars and the scroll back.
    DisposableEffect(Unit) { onDispose { if (zoom.isZoomed) currentOnZoomChange(false) } }

    val description = stringResource(R.string.viewer_page_description, index + 1, pageCount, name)
    val toggleBarLabel = stringResource(R.string.viewer_toggle_bar)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(pageSize.width.toFloat() / pageSize.height)
            // The zoomed page is drawn over its neighbours.
            .zIndex(if (zoom.isZoomed) 1f else 0f)
            .onSizeChanged {
                slot = Viewport(it.width.toFloat(), it.height.toFloat())
                widthPx = it.width
            }
            .semantics {
                contentDescription = description
                // TalkBack cannot use the tap gesture, so the same toggle is offered as its click action.
                onClick(label = toggleBarLabel) { currentOnTap(); true }
            }
            .zoomGestures(
                zoom = { zoom },
                viewport = { slot },
                onZoomChange = { newZoom ->
                    val wasZoomed = zoom.isZoomed
                    zoom = newZoom
                    if (newZoom.isZoomed != wasZoomed) currentOnZoomChange(newZoom.isZoomed)
                },
                onTap = { currentOnTap() },
            )
            .graphicsLayer {
                scaleX = zoom.scale
                scaleY = zoom.scale
                translationX = zoom.offsetX
                translationY = zoom.offsetY
            }
            .background(MaterialTheme.viewerColors.content.copy(alpha = PLACEHOLDER_ALPHA)),
    ) {
        bitmap?.let { page ->
            Image(bitmap = page, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        }
    }
}

private const val PLACEHOLDER_ALPHA = 0.08f
