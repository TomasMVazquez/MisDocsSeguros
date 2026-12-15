package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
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
import com.applications.toms.misdocsseguros.feature.library.presentation.share.OnShareOptionsAction
import com.applications.toms.misdocsseguros.feature.library.presentation.share.ShareOptionsSheet

/** [pdfRenderer] is null until the screen has opened the PDF (and always for images). */
@Composable
fun DocumentViewerContent(
    state: DocumentViewerUiState,
    onAction: (DocumentViewerUiAction) -> Unit,
    pdfRenderer: PdfPageRenderer?,
    pagesListState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val onBack = { onAction(DocumentViewerUiAction.OnBackClick) }
    val onTap = { onAction(DocumentViewerUiAction.OnContentTap) }
    val onLoadFailed = { onAction(DocumentViewerUiAction.OnContentLoadFailed) }
    val onShare = { onAction(DocumentViewerUiAction.OnShareClick) }
    when (val content = state.content) {
        ViewerContent.Loading -> ViewerFrame(name = state.name, isBarVisible = true, isPreparingShare = false, onBack = onBack, onShare = null, modifier = modifier) {
            ViewerLoading()
        }
        is ViewerContent.Image -> ViewerFrame(
            name = state.name,
            isBarVisible = state.areBarsVisible,
            isPreparingShare = state.isPreparingShare,
            onBack = onBack,
            onShare = onShare,
            modifier = modifier,
        ) {
            ZoomableImage(path = content.path, name = state.name.orEmpty(), onTap = onTap, onLoadFailed = onLoadFailed)
        }
        is ViewerContent.Pdf -> ViewerFrame(
            name = state.name,
            isBarVisible = state.areBarsVisible,
            isPreparingShare = state.isPreparingShare,
            onBack = onBack,
            onShare = onShare,
            modifier = modifier,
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
        ViewerContent.Error -> ViewerError(name = state.name, onBack = onBack, modifier = modifier)
    }
    if (state.isShareOptionsVisible) {
        ShareOptionsSheet(
            onAction = { option ->
                onAction(
                    when (option) {
                        OnShareOptionsAction.OnAsIs -> DocumentViewerUiAction.OnShareAsIsClick
                        OnShareOptionsAction.OnWithWatermark -> DocumentViewerUiAction.OnShareWithWatermarkClick
                        OnShareOptionsAction.OnDismiss -> DocumentViewerUiAction.OnShareOptionsDismiss
                    },
                )
            },
        )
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
