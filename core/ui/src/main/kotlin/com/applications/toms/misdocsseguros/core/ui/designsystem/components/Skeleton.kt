package com.applications.toms.misdocsseguros.core.ui.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter

/** Plain block shown where a thumbnail will appear; `outlineVariant` stands out on cards painted `surfaceVariant`. */
@Composable
fun skeletonPainter(): Painter {
    val color = MaterialTheme.colorScheme.outlineVariant
    return remember(color) { ColorPainter(color) }
}
