package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions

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
    val isEditing: Boolean = false,
) {
    val canSave: Boolean get() = !name.isNullOrBlank() && selectedCategoryId != null && !isSaving
    val canClearName: Boolean get() = !name.isNullOrEmpty()
}
