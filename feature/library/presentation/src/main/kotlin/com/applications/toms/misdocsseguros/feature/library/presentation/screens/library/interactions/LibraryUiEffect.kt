package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile

sealed interface LibraryUiEffect {
    data object LaunchPhotoPicker : LibraryUiEffect
    data object LaunchFilePicker : LibraryUiEffect
    data object RequestCameraPermission : LibraryUiEffect
    data class LaunchCamera(val outputUri: String) : LibraryUiEffect
    data object OpenAppSettings : LibraryUiEffect

    /**
     * [suggestedName] is null when the screen should propose its default name; [categoryId] is the
     * active filter, so the new document lands in the list being viewed (null with «All»).
     */
    data class NavigateToDocumentDetails(val sourceUri: String, val suggestedName: String?, val categoryId: Long?) : LibraryUiEffect
    /** A camera photo goes through the crop first; gallery and files go straight to the details. */
    data class NavigateToCrop(val photoUri: String, val suggestedName: String?, val categoryId: Long?) : LibraryUiEffect
    /** A scan photo goes to the corner adjustment, then to the details as a PDF. */
    data class NavigateToScan(val photoUri: String, val suggestedName: String?, val categoryId: Long?) : LibraryUiEffect
    data class ShowError(val message: UiText) : LibraryUiEffect
    data class NavigateToDocumentViewer(val documentId: String) : LibraryUiEffect
    data object NavigateToCategories : LibraryUiEffect
    data object NavigateToSettings : LibraryUiEffect
    data object NavigateToPdfSelection : LibraryUiEffect
    data class NavigateToEditDocument(val documentId: String) : LibraryUiEffect
    data class NavigateToWatermark(val documentIds: List<String>) : LibraryUiEffect
    data class LaunchShare(val files: List<ShareFile>) : LibraryUiEffect
}
