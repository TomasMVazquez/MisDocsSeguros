package com.applications.toms.misdocsseguros.core.ui.designsystem.color

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Full-screen media viewer colors; the same in light and dark (docs/design/mockups/HU-18.html). */
@Immutable
data class AppViewerColors(
    val background: Color = ViewerBackground,
    val content: Color = ViewerOnBackground,
    /** Top of the gradient behind the viewer bar, so white text stays readable over light images. */
    val barScrim: Color = ViewerBarScrim,
    /** Dims the part of a photo that a crop frame leaves out. */
    val cropScrim: Color = ViewerCropScrim,
)

internal val LocalAppViewerColors = staticCompositionLocalOf { AppViewerColors() }

val MaterialTheme.viewerColors: AppViewerColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppViewerColors.current
