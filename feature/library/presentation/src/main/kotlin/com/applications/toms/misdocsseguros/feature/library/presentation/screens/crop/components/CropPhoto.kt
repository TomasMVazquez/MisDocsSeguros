package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components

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
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.CropState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi

/** The photo fitted to the stage with the crop frame over it; the box takes the photo's own proportions once they are known. */
@Composable
internal fun CropPhoto(
    photoUri: String,
    frame: CropFrameUi,
    screenState: CropState,
    onLoadFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var aspectRatio by remember(photoUri) { mutableStateOf<Float?>(null) }
    val fitted = aspectRatio?.let { Modifier.aspectRatio(it) } ?: Modifier.fillMaxSize()
    Box(
        modifier = modifier
            .padding(MaterialTheme.sizes.cropStagePadding)
            .then(fitted)
            .onSizeChanged { screenState.photoSize = it },
    ) {
        AsyncImage(
            model = photoUri,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onSuccess = { success ->
                val size = success.painter.intrinsicSize
                if (size.isSpecified && size.height > 0f) aspectRatio = size.width / size.height
            },
            onError = { onLoadFailed() },
            modifier = Modifier.matchParentSize(),
        )
        CropFrameOverlay(frame = frame, modifier = Modifier.matchParentSize())
    }
}
