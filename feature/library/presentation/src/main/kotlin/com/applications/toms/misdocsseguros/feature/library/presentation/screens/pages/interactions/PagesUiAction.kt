package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions

sealed interface PagesUiAction {
    data object OnAddPageClick : PagesUiAction
    data class OnPhotoTaken(val success: Boolean) : PagesUiAction
    data object OnCameraLaunchFailed : PagesUiAction

    /** The camera permission was revoked since the first page, so no page can be added. */
    data object OnCameraPermissionRevoked : PagesUiAction
    data object OnFinishClick : PagesUiAction
    data object OnBackClick : PagesUiAction
    data object OnDiscardConfirm : PagesUiAction
    data object OnDiscardDismiss : PagesUiAction
}
