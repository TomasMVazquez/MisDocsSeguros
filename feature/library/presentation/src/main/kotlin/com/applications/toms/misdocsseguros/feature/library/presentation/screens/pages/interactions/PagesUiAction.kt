package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions

sealed interface PagesUiAction {
    data object OnAddPageClick : PagesUiAction
    data class OnPhotoTaken(val success: Boolean) : PagesUiAction
    data object OnCameraLaunchFailed : PagesUiAction

    data object OnCameraPermissionRevoked : PagesUiAction
    data object OnFinishClick : PagesUiAction
    data object OnBackClick : PagesUiAction
    data object OnDiscardConfirm : PagesUiAction
    data object OnDiscardDismiss : PagesUiAction
}
