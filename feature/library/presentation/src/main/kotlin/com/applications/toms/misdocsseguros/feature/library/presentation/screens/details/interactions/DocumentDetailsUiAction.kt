package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions

sealed interface DocumentDetailsUiAction {
    data class OnNameSuggested(val name: String) : DocumentDetailsUiAction
    data class OnNameChange(val name: String) : DocumentDetailsUiAction
    data class OnCategoryClick(val categoryId: Long) : DocumentDetailsUiAction
    data object OnSaveClick : DocumentDetailsUiAction
    data object OnCloseClick : DocumentDetailsUiAction
}
