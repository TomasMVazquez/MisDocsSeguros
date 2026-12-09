package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerError
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerFrame
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerLoading
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ZoomableImage
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.ViewerContent

@Composable
fun DocumentViewerContent(
    state: DocumentViewerUiState,
    onAction: (DocumentViewerUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onBack = { onAction(DocumentViewerUiAction.OnBackClick) }
    when (val content = state.content) {
        ViewerContent.Loading -> ViewerFrame(name = state.name, isBarVisible = true, onBack = onBack, modifier = modifier) {
            ViewerLoading()
        }
        is ViewerContent.Image -> ViewerFrame(name = state.name, isBarVisible = state.areBarsVisible, onBack = onBack, modifier = modifier) {
            ZoomableImage(
                path = content.path,
                name = state.name.orEmpty(),
                onTap = { onAction(DocumentViewerUiAction.OnContentTap) },
                onLoadFailed = { onAction(DocumentViewerUiAction.OnContentLoadFailed) },
            )
        }
        ViewerContent.Error -> ViewerError(name = state.name, onBack = onBack, modifier = modifier)
    }
}

@PreviewLightDark
@Composable
private fun DocumentViewerLoadingPreview() {
    AppTheme { DocumentViewerContent(state = DocumentViewerUiState(name = "DNI"), onAction = {}) }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DocumentViewerErrorPreview() {
    AppTheme { DocumentViewerContent(state = DocumentViewerUiState(name = "DNI", content = ViewerContent.Error), onAction = {}) }
}
