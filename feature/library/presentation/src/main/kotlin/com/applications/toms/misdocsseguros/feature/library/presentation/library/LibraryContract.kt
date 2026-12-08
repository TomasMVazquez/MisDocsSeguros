package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText
import kotlin.time.Instant

@Immutable
data class LibraryUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentCardUi> = emptyList(),
    val isAddSheetVisible: Boolean = false,
)

@Immutable
data class DocumentCardUi(
    val id: String,
    val name: String,
    val categoryLabel: UiText,
    val createdAt: Instant,
    /** Absolute path resolved by :data; null shows the generic document icon. */
    val thumbnailPath: String?,
    /** False for PDFs until their viewer exists (HU-19): the card is not tappable. */
    val isViewable: Boolean,
)

sealed interface LibraryUiAction {
    data object OnAddClick : LibraryUiAction
    data object OnAddSheetDismiss : LibraryUiAction
    data object OnImportFromGalleryClick : LibraryUiAction

    /** Result of the system photo picker; null when the user closed it without choosing. */
    data class OnPhotoPicked(val uri: String?) : LibraryUiAction
    data object OnImportFromFilesClick : LibraryUiAction

    /** Result of the system file picker; null when the user closed it without choosing. */
    data class OnFilePicked(val uri: String?) : LibraryUiAction
    data class OnDocumentClick(val id: String) : LibraryUiAction
}

sealed interface LibraryUiEffect {
    data object LaunchPhotoPicker : LibraryUiEffect
    data object LaunchFilePicker : LibraryUiEffect

    /** [suggestedName] is null when the screen should propose its default name. */
    data class NavigateToDocumentDetails(val sourceUri: String, val suggestedName: String?) : LibraryUiEffect
    data class ShowError(val message: UiText) : LibraryUiEffect
    data class NavigateToDocumentViewer(val documentId: String) : LibraryUiEffect
}
