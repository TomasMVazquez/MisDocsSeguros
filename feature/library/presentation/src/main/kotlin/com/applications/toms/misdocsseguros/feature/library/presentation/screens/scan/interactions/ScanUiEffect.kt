package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface ScanUiEffect {
    data class NavigateToDetails(val pdfUri: String) : ScanUiEffect
    data object NavigateBack : ScanUiEffect
    data class ShowError(val message: UiText) : ScanUiEffect
}
