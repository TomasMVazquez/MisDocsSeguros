package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class LibraryUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentCardUi> = emptyList(),
    val isAddSheetVisible: Boolean = false,
)
