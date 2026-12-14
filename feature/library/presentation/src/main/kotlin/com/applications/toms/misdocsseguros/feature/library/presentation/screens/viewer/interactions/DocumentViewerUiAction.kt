package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed interface DocumentViewerUiAction {
    data object OnContentTap : DocumentViewerUiAction

    /** The file exists but the image loader or the PDF renderer could not read it. */
    data object OnContentLoadFailed : DocumentViewerUiAction
    data class OnPdfOpened(val pageCount: Int) : DocumentViewerUiAction
    data class OnCurrentPageChanged(val index: Int) : DocumentViewerUiAction
    data class OnPageZoomChanged(val isZoomed: Boolean) : DocumentViewerUiAction
    data object OnBackClick : DocumentViewerUiAction
    data object OnShareClick : DocumentViewerUiAction
    data object OnShareAsIsClick : DocumentViewerUiAction
    data object OnShareWithWatermarkClick : DocumentViewerUiAction
    data object OnShareOptionsDismiss : DocumentViewerUiAction

    /** The screen came back to the foreground, possibly from the system share sheet. */
    data object OnScreenResumed : DocumentViewerUiAction

    /** The share sheet was opened; only from then on does coming back mean the copies can go. */
    data object OnShareLaunched : DocumentViewerUiAction
}
