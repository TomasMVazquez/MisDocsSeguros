package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed interface DocumentViewerUiAction {
    data object OnImageTap : DocumentViewerUiAction

    /** The file exists but the image loader could not decode it. */
    data object OnImageLoadFailed : DocumentViewerUiAction
    data object OnBackClick : DocumentViewerUiAction
}
