package com.applications.toms.misdocsseguros.feature.library.presentation.details

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText

@Immutable
data class DocumentDetailsUiState(
    val sourceUri: String,
    /** Null until the screen provides the suggested name, which needs string resources. */
    val name: String? = null,
    val nameError: UiText? = null,
    val categories: List<CategoryChipUi> = emptyList(),
    val selectedCategoryId: Long? = null,
    val isSaving: Boolean = false,
) {
    val canSave: Boolean get() = !name.isNullOrBlank() && selectedCategoryId != null && !isSaving
}

@Immutable
data class CategoryChipUi(val id: Long, val label: UiText)

sealed interface DocumentDetailsUiAction {
    data class OnNameSuggested(val name: String) : DocumentDetailsUiAction
    data class OnNameChange(val name: String) : DocumentDetailsUiAction
    data class OnCategoryClick(val categoryId: Long) : DocumentDetailsUiAction
    data object OnSaveClick : DocumentDetailsUiAction
    data object OnCloseClick : DocumentDetailsUiAction
}

sealed interface DocumentDetailsUiEffect {
    data object NavigateBack : DocumentDetailsUiEffect
    data class ShowError(val message: UiText) : DocumentDetailsUiEffect
}
