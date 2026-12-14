package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.skeletonPainter
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun PageThumbnail(imageUri: String, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.medium
    AsyncImage(
        model = imageUri,
        imageLoader = currentDocumentImageLoader(),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        placeholder = skeletonPainter(),
        error = painterResource(CoreUiR.drawable.ic_document),
        fallback = painterResource(CoreUiR.drawable.ic_document),
        modifier = modifier
            .fillMaxWidth()
            .height(MaterialTheme.sizes.scanPageHeight)
            .clip(shape)
            .border(MaterialTheme.sizes.pageBorder, MaterialTheme.colorScheme.outlineVariant, shape),
    )
}

@PreviewLightDark
@Composable
private fun PageThumbnailPreview() {
    AppTheme { PageThumbnail(imageUri = "") }
}
