package com.applications.toms.misdocsseguros.feature.library.presentation.viewer

/**
 * Zoom of an image fitted to a [Viewport]. Offsets are the translation applied around the
 * viewport centre (as `graphicsLayer` does with its default transform origin).
 */
data class ZoomState(val scale: Float = MIN_SCALE, val offsetX: Float = 0f, val offsetY: Float = 0f) {
    val isZoomed: Boolean get() = scale > MIN_SCALE
}

data class Viewport(val width: Float, val height: Float)

const val MIN_SCALE = 1f
const val MAX_SCALE = 5f
const val DOUBLE_TAP_SCALE = 2.5f

/** Pinch around ([centroidX], [centroidY]) and drag by ([panX], [panY]), kept inside the image. */
fun ZoomState.transformed(
    viewport: Viewport,
    centroidX: Float,
    centroidY: Float,
    panX: Float,
    panY: Float,
    zoomChange: Float,
): ZoomState = TODO("TDD RED")

/** Zooms in on the tapped point, or back to the fitted image when already zoomed. */
fun ZoomState.doubleTapped(viewport: Viewport, tapX: Float, tapY: Float): ZoomState = TODO("TDD RED")
