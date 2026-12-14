package com.applications.toms.misdocsseguros.core.ui.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Component sizes from the approved mockups (docs/design/mockups/HU-10.html). */
@Immutable
data class AppSizes(
    val documentThumbnailWidth: Dp = 44.dp,
    val documentThumbnailHeight: Dp = 56.dp,
    val documentPreviewHeight: Dp = 160.dp,
    val categoryIconCell: Dp = 48.dp,
    /** Bottom space of a list so the floating action button never covers its last item. */
    val fabClearance: Dp = 88.dp,
    val dragElevation: Dp = 8.dp,
    val dragEdgeScrollZone: Dp = 72.dp,
    val dragEdgeScrollStep: Dp = 10.dp,
    val cropHandle: Dp = 20.dp,
    val cropTouchTarget: Dp = 48.dp,
    val cropFrameStroke: Dp = 2.dp,
    /** Room around the photo so the handles at its borders can still be grabbed. */
    val cropStagePadding: Dp = 24.dp,
    val selectionCellHeight: Dp = 96.dp,
    val orderBadge: Dp = 24.dp,
    val selectionBorder: Dp = 3.dp,
    val scanPageHeight: Dp = 150.dp,
    val pageBorder: Dp = 1.dp,
    /** Tallest the watermark preview grows, so the controls below stay in reach on a small phone. */
    val watermarkPreviewMaxHeight: Dp = 320.dp,
    val colorSwatch: Dp = 32.dp,
)

internal val LocalAppSizes = staticCompositionLocalOf { AppSizes() }

/** Size tokens read as `MaterialTheme.sizes.documentThumbnailWidth`. */
val MaterialTheme.sizes: AppSizes
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSizes.current
