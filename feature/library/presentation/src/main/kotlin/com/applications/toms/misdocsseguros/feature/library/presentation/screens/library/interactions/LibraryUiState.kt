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
    val isAddSheetVisible: Boolean = false,
    /** The ⋮ menu of the top bar. */
    val isTopMenuVisible: Boolean = false,
    /** Card whose ⋮ menu is open. */
    val menuDocumentId: String? = null,
    val pendingDeletion: PendingDeletionUi? = null,
    val isDeleting: Boolean = false,
)
