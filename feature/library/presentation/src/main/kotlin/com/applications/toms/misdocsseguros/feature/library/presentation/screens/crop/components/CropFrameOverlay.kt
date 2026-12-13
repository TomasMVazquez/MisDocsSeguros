package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi

/** Dims what the frame leaves out and draws the frame with its eight handles over a photo of the same size. */
@Composable
internal fun CropFrameOverlay(frame: CropFrameUi, modifier: Modifier = Modifier) {
    val scrim = MaterialTheme.viewerColors.cropScrim
    val lineColor = MaterialTheme.viewerColors.content
    val handleColor = MaterialTheme.colorScheme.primary
    val handleRadius = MaterialTheme.sizes.cropHandle / 2
    val strokeWidth = MaterialTheme.sizes.cropFrameStroke
    Canvas(modifier = modifier) {
        val left = frame.left * size.width
        val top = frame.top * size.height
        val right = frame.right * size.width
        val bottom = frame.bottom * size.height
        drawRect(scrim, Offset.Zero, Size(size.width, top))
        drawRect(scrim, Offset(0f, bottom), Size(size.width, size.height - bottom))
        drawRect(scrim, Offset(0f, top), Size(left, bottom - top))
        drawRect(scrim, Offset(right, top), Size(size.width - right, bottom - top))
        drawRect(lineColor, Offset(left, top), Size(right - left, bottom - top), style = Stroke(strokeWidth.toPx()))
        val centerX = (left + right) / 2
        val centerY = (top + bottom) / 2
        listOf(
            Offset(left, top), Offset(centerX, top), Offset(right, top),
            Offset(right, centerY), Offset(right, bottom), Offset(centerX, bottom),
            Offset(left, bottom), Offset(left, centerY),
        ).forEach { center ->
            drawCircle(lineColor, handleRadius.toPx() + strokeWidth.toPx(), center)
            drawCircle(handleColor, handleRadius.toPx(), center)
        }
    }
}
