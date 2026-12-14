package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.ScanState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiState

/** The photo fitted to the stage with the quad over it; the box takes the photo's own proportions once they are known. */
@Composable
internal fun ScanPhoto(
    state: ScanUiState,
    screenState: ScanState,
    onAction: (ScanUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var aspectRatio by remember(state.photoUri) { mutableStateOf<Float?>(null) }
    val fitted = aspectRatio?.let { Modifier.aspectRatio(it) } ?: Modifier.fillMaxSize()
    Box(
        modifier = modifier
            .padding(MaterialTheme.sizes.cropStagePadding)
            .then(fitted)
            .onSizeChanged { screenState.photoSize = it },
    ) {
        AsyncImage(
            model = state.photoUri,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onSuccess = { success ->
                val size = success.painter.intrinsicSize
                if (size.isSpecified && size.height > 0f) aspectRatio = size.width / size.height
            },
            onError = { onAction(ScanUiAction.OnPhotoLoadFailed) },
            modifier = Modifier.matchParentSize(),
        )
        QuadOverlay(quad = state.quad, modifier = Modifier.matchParentSize())
        QuadCorner.entries.forEach { which ->
            QuadHandleNode(
                which = which,
                position = state.quad.corner(which),
                screenState = screenState,
                onAction = onAction,
            )
        }
    }
}
