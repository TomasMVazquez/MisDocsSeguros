package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.Viewport
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.ZoomState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.doubleTapped
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.transformed

/**
 * Tap, double tap and pinch zoom shared by the image and the PDF pages. A one-finger drag is
 * only taken while zoomed, so outside the zoom it still scrolls the list of PDF pages.
 * The detectors start once, so the lambdas must read the latest state.
 */
internal fun Modifier.zoomGestures(
    zoom: () -> ZoomState,
    viewport: () -> Viewport,
    onZoomChange: (ZoomState) -> Unit,
    onTap: () -> Unit,
): Modifier = this
    .pointerInput(Unit) {
        detectTapGestures(
            onTap = { onTap() },
            onDoubleTap = { point -> onZoomChange(zoom().doubleTapped(viewport(), point.x, point.y)) },
        )
    }
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
                val event = awaitPointerEvent()
                val fingers = event.changes.count { it.pressed }
                if (fingers >= 2 || zoom().isZoomed) {
                    val zoomChange = event.calculateZoom()
                    val pan = event.calculatePan()
                    if (zoomChange != 1f || pan != Offset.Zero) {
                        val centroid = event.calculateCentroid(useCurrent = false)
                        onZoomChange(zoom().transformed(viewport(), centroid.x, centroid.y, pan.x, pan.y, zoomChange))
                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                    }
                }
            } while (event.changes.any { it.pressed })
        }
    }
