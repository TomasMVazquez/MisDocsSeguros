package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

/**
 * Zoom of an image fitted to a [Viewport]. Offsets are the translation applied around the
 * viewport centre (as `graphicsLayer` does with its default transform origin).
 */
data class ZoomState(val scale: Float = MIN_SCALE, val offsetX: Float = 0f, val offsetY: Float = 0f) {
    val isZoomed: Boolean get() = scale > MIN_SCALE
}

/**
 * The on-screen area and the size of the image fitted inside it. With `ContentScale.Fit` the
 * content is smaller than the viewport on one axis (black bands), which limits how far it can move.
 */
data class Viewport(
    val width: Float,
    val height: Float,
    val contentWidth: Float = width,
    val contentHeight: Float = height,
)

/** The same viewport with an image of [imageWidth] × [imageHeight] fitted inside it. */
internal fun Viewport.withFittedImage(imageWidth: Float, imageHeight: Float): Viewport {
    val fit = minOf(width / imageWidth, height / imageHeight)
    return copy(contentWidth = imageWidth * fit, contentHeight = imageHeight * fit)
}

const val MIN_SCALE = 1f
const val MAX_SCALE = 5f
const val DOUBLE_TAP_SCALE = 2.5f

/** Pinch around ([centroidX], [centroidY]) and drag by ([panX], [panY]); the image never leaves the screen. */
internal fun ZoomState.transformed(
    viewport: Viewport,
    centroidX: Float,
    centroidY: Float,
    panX: Float,
    panY: Float,
    zoomChange: Float,
): ZoomState {
    val newScale = (scale * zoomChange).coerceIn(MIN_SCALE, MAX_SCALE)
    if (newScale == MIN_SCALE) return ZoomState()
    // Keeps the content point under the centroid fixed while the scale changes.
    val ratio = newScale / scale
    return ZoomState(
        scale = newScale,
        offsetX = ((centroidX - viewport.width / 2) * (1 - ratio) + offsetX * ratio + panX)
            .clampToEdge(newScale, viewport.contentWidth, viewport.width),
        offsetY = ((centroidY - viewport.height / 2) * (1 - ratio) + offsetY * ratio + panY)
            .clampToEdge(newScale, viewport.contentHeight, viewport.height),
    )
}

internal fun ZoomState.doubleTapped(viewport: Viewport, tapX: Float, tapY: Float): ZoomState =
    if (isZoomed) {
        ZoomState()
    } else {
        ZoomState(
            scale = DOUBLE_TAP_SCALE,
            offsetX = ((viewport.width / 2 - tapX) * (DOUBLE_TAP_SCALE - 1)).clampToEdge(DOUBLE_TAP_SCALE, viewport.contentWidth, viewport.width),
            offsetY = ((viewport.height / 2 - tapY) * (DOUBLE_TAP_SCALE - 1)).clampToEdge(DOUBLE_TAP_SCALE, viewport.contentHeight, viewport.height),
        )
    }

/**
 * The scaled image may move until its own edge reaches the screen edge; while it is still
 * smaller than the screen on that axis it stays centred.
 */
private fun Float.clampToEdge(scale: Float, contentLength: Float, viewportLength: Float): Float {
    val max = maxOf(0f, (scale * contentLength - viewportLength) / 2)
    return coerceIn(-max, max)
}
