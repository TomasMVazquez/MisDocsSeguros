package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText

@Immutable
data class LibraryUiState(
    val isLoading: Boolean = true,
    /** Already filtered by the selected category. */
    val documents: List<DocumentCardUi> = emptyList(),
    /** Empty while the library has no documents at all: the chips are hidden. */
    val filters: List<CategoryFilterUi> = emptyList(),
    /** Label of the selected category when it has no documents, for its own empty state. */
    val emptyCategoryLabel: UiText? = null,
    /** Null while the search is closed; empty while it is open without text. */
    val searchQuery: String? = null,
    val canSearch: Boolean = false,
    /** The library has at least one image, so a PDF can be made from images. */
    val hasImages: Boolean = false,
    /** The text matches no document of the selected category. */
    val noSearchResults: Boolean = false,
    val isAddSheetVisible: Boolean = false,
    val isTopMenuVisible: Boolean = false,
    /** Filled by the screen: the phone has a camera. */
    val canTakePhoto: Boolean = false,
    val isCameraSettingsDialogVisible: Boolean = false,
    /** Card whose ⋮ menu is open. */
    val menuDocumentId: String? = null,
    val pendingDeletion: PendingDeletionUi? = null,
    val isDeleting: Boolean = false,
    /** Null outside selection mode. */
    val selection: Set<String>? = null,
    val isPreparingShare: Boolean = false,
    /** Documents waiting for the choice «as is» or «with watermark»; null while the sheet is closed. */
    val pendingShareIds: Set<String>? = null,
)
