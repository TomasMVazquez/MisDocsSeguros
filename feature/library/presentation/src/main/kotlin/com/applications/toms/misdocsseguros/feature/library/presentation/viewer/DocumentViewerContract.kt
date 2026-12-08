package com.applications.toms.misdocsseguros.feature.library.presentation.viewer

import androidx.compose.runtime.Immutable

@Immutable
data class DocumentViewerUiState(
    /** Null until the document loads, or when it could not be found. */
    val name: String? = null,
    val content: ViewerContent = ViewerContent.Loading,
    val areBarsVisible: Boolean = true,
)

sealed interface ViewerContent {
    data object Loading : ViewerContent
    data class Image(val path: String) : ViewerContent
    data object Error : ViewerContent
}

sealed interface DocumentViewerUiAction {
    data object OnImageTap : DocumentViewerUiAction

    /** The file exists but the image loader could not decode it. */
    data object OnImageLoadFailed : DocumentViewerUiAction
    data object OnBackClick : DocumentViewerUiAction
}

sealed interface DocumentViewerUiEffect {
    data object NavigateBack : DocumentViewerUiEffect
}
