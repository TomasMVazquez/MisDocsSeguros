package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.PageIndicator
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.PdfPages
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerError
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerFrame
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ViewerLoading
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components.ZoomableImage
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.ViewerContent

/** [pdfRenderer] is null until the screen has opened the PDF (and always for images). */
@Composable
fun DocumentViewerContent(
    state: DocumentViewerUiState,
    onAction: (DocumentViewerUiAction) -> Unit,
    pdfRenderer: PdfPageRenderer?,
    pagesListState: LazyListState,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val onBack = { onAction(DocumentViewerUiAction.OnBackClick) }
    val onTap = { onAction(DocumentViewerUiAction.OnContentTap) }
    val onLoadFailed = { onAction(DocumentViewerUiAction.OnContentLoadFailed) }
    val onShare = { onAction(DocumentViewerUiAction.OnShareClick) }
    Box(modifier = modifier.fillMaxSize()) {
        when (val content = state.content) {
            ViewerContent.Loading -> ViewerFrame(name = state.name, isBarVisible = true, isPreparingShare = false, onBack = onBack, onShare = null) {
                ViewerLoading()
            }
            is ViewerContent.Image -> ViewerFrame(
                name = state.name,
                isBarVisible = state.areBarsVisible,
                isPreparingShare = state.isPreparingShare,
                onBack = onBack,
                onShare = onShare,
            ) {
                ZoomableImage(path = content.path, name = state.name.orEmpty(), onTap = onTap, onLoadFailed = onLoadFailed)
            }
            is ViewerContent.Pdf -> ViewerFrame(
                name = state.name,
                isBarVisible = state.areBarsVisible,
                isPreparingShare = state.isPreparingShare,
                onBack = onBack,
                onShare = onShare,
            ) {
                if (pdfRenderer == null || content.pageCount == 0) {
                    ViewerLoading()
                } else {
                    PdfPages(
                        name = state.name.orEmpty(),
                        renderer = pdfRenderer,
                        listState = pagesListState,
                        onAction = onAction,
                    )
                    if (state.areBarsVisible) PageIndicator(currentPage = content.currentPage, pageCount = content.pageCount)
                }
            }
            ViewerContent.Error -> ViewerError(name = state.name, onBack = onBack)
        }
    SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@PreviewLightDark
@Composable
private fun DocumentViewerLoadingPreview() {
    AppTheme {
        DocumentViewerContent(
            state = DocumentViewerUiState(name = "DNI"),
            onAction = {},
            pdfRenderer = null,
            pagesListState = rememberLazyListState(),
        )
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DocumentViewerErrorPreview() {
    AppTheme {
        DocumentViewerContent(
            state = DocumentViewerUiState(name = "DNI", content = ViewerContent.Error),
            onAction = {},
            pdfRenderer = null,
            pagesListState = rememberLazyListState(),
        )
    }
}
