package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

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

    /** [categoryId] is null for «All». */
    data class OnCategoryFilterClick(val categoryId: Long?) : LibraryUiAction
}
