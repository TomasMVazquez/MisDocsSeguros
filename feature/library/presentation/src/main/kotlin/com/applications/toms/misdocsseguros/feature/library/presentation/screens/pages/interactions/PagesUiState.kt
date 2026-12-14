package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class PagesUiState(
    val pages: List<ScanPageUi>,
    val isWorking: Boolean = false,
    val isDiscardDialogVisible: Boolean = false,
)
