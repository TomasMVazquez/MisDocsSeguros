package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.Viewport
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.ZoomState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.doubleTapped
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.transformed
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.withFittedImage
import java.io.File

@Composable
internal fun ZoomableImage(
    path: String,
    name: String,
    onTap: () -> Unit,
    onLoadFailed: () -> Unit,
) {
    // Plain remember on purpose: after a rotation the image is fitted again (spec, AC3).
    var zoom by remember { mutableStateOf(ZoomState()) }
    var viewportSize by remember { mutableStateOf(Viewport(0f, 0f)) }
    var imageSize by remember { mutableStateOf<Size?>(null) }
    // The gesture detectors start once, so they must read the latest sizes, not the first ones.
    val viewport by rememberUpdatedState(
        imageSize
            ?.takeIf { it.isSpecified && it.width > 0f && it.height > 0f }
            ?.let { viewportSize.withFittedImage(it.width, it.height) }
            ?: viewportSize,
    )
    val currentOnTap by rememberUpdatedState(onTap)
    val isDecoding = imageSize == null
    val toggleBarLabel = stringResource(R.string.viewer_toggle_bar)
    val file = remember(path) { File(path) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = file,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = stringResource(R.string.viewer_image_description, name),
            contentScale = ContentScale.Fit,
            onSuccess = { success -> imageSize = success.painter.intrinsicSize },
            onError = { onLoadFailed() },
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewportSize = Viewport(it.width.toFloat(), it.height.toFloat()) }
                // TalkBack cannot use the tap gesture, so the same toggle is offered as its click action.
                .semantics { onClick(label = toggleBarLabel) { currentOnTap(); true } }
                // Gestures read untransformed coordinates, so they go before graphicsLayer.
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { currentOnTap() },
                        onDoubleTap = { point -> zoom = zoom.doubleTapped(viewport, point.x, point.y) },
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoomChange, _ ->
                        zoom = zoom.transformed(viewport, centroid.x, centroid.y, pan.x, pan.y, zoomChange)
                    }
                }
                .graphicsLayer {
                    scaleX = zoom.scale
                    scaleY = zoom.scale
                    translationX = zoom.offsetX
                    translationY = zoom.offsetY
                },
        )
        if (isDecoding) ViewerLoading()
    }
}
