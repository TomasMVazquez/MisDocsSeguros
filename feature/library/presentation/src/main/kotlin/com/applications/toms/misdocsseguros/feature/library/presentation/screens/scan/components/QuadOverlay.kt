package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad

/** Dims what the quad leaves out and draws the quad with its four handles over a photo of the same size. */
@Composable
internal fun QuadOverlay(quad: Quad, modifier: Modifier = Modifier) {
    val scrim = MaterialTheme.viewerColors.cropScrim
    val lineColor = MaterialTheme.viewerColors.content
    val handleColor = MaterialTheme.colorScheme.primary
    val handleRadius = MaterialTheme.sizes.cropHandle / 2
    val strokeWidth = MaterialTheme.sizes.cropFrameStroke
    Canvas(modifier = modifier) {
        val points = quad.corners.map { Offset(it.x * size.width, it.y * size.height) }
        val outline = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        val outside = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addPath(outline)
        }
        drawPath(outside, scrim)
        drawPath(outline, lineColor, style = Stroke(strokeWidth.toPx()))
        points.forEach { center ->
            drawCircle(lineColor, handleRadius.toPx() + strokeWidth.toPx(), center)
            drawCircle(handleColor, handleRadius.toPx(), center)
        }
    }
}
