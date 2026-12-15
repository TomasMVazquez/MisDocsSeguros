package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class PdfSelectionUiState(
    val isLoading: Boolean = true,
    val images: List<SelectableImageUi> = emptyList(),
    val selectedCount: Int = 0,
    val isCreating: Boolean = false,
) {
    val canCreate: Boolean get() = selectedCount > 0 && !isCreating
}
