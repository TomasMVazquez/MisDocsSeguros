package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

sealed interface LibraryUiAction {
    data object OnAddClick : LibraryUiAction
    data object OnAddSheetDismiss : LibraryUiAction
    data object OnImportFromGalleryClick : LibraryUiAction

    /** Result of the system photo picker; null when the user closed it without choosing. */
    data class OnPhotoPicked(val uri: String?) : LibraryUiAction
    data object OnImportFromFilesClick : LibraryUiAction
    data object OnTakePhotoClick : LibraryUiAction
    data object OnScanClick : LibraryUiAction

    /** [canAskAgain] is false when the system will no longer show the permission dialog. */
    data class OnCameraPermissionResult(val granted: Boolean, val canAskAgain: Boolean) : LibraryUiAction

    /** Result of the system camera; the names are «Foto <fecha>» and «Escaneo <fecha>», for whichever of the two was started. */
    data class OnPhotoTaken(val success: Boolean, val suggestedName: String, val suggestedScanName: String) : LibraryUiAction

    /** No camera app answered. */
    data object OnCameraLaunchFailed : LibraryUiAction
    data object OnOpenAppSettingsClick : LibraryUiAction
    data object OnCameraSettingsDialogDismiss : LibraryUiAction

    /** Result of the system file picker; null when the user closed it without choosing. */
    data class OnFilePicked(val uri: String?) : LibraryUiAction
    data class OnDocumentClick(val id: String) : LibraryUiAction

    /** [categoryId] is null for «All». */
    data class OnCategoryFilterClick(val categoryId: Long?) : LibraryUiAction

    data object OnSearchOpen : LibraryUiAction
    data class OnSearchQueryChange(val query: String) : LibraryUiAction

    /** «←» in the search bar or the system back. */
    data object OnSearchClose : LibraryUiAction

    /** ⋮ button or long press on a card. */
    data class OnDocumentMenuClick(val id: String) : LibraryUiAction
    data object OnDocumentMenuDismiss : LibraryUiAction
    data class OnEditDocumentClick(val id: String) : LibraryUiAction
    data class OnDeleteDocumentClick(val id: String) : LibraryUiAction
    data object OnDeleteConfirm : LibraryUiAction
    data object OnDeleteCancel : LibraryUiAction
    data object OnTopMenuClick : LibraryUiAction
    data object OnTopMenuDismiss : LibraryUiAction
    data object OnCategoriesClick : LibraryUiAction
    data object OnSettingsClick : LibraryUiAction
    data object OnCreatePdfClick : LibraryUiAction

    data class OnShareDocumentClick(val id: String) : LibraryUiAction

    data object OnShareManyClick : LibraryUiAction
    data object OnSelectionClose : LibraryUiAction
    data object OnShareSelectedClick : LibraryUiAction
    data object OnShareAsIsClick : LibraryUiAction
    data object OnShareWithWatermarkClick : LibraryUiAction
    data object OnShareOptionsDismiss : LibraryUiAction

    /** The screen came back to the foreground, possibly from the system share sheet. */
    data object OnScreenResumed : LibraryUiAction

    /** The share sheet was opened; only from then on does coming back mean the copies can go. */
    data object OnShareLaunched : LibraryUiAction
}
