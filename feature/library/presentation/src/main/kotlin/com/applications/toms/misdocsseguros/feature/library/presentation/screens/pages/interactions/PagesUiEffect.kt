package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface PagesUiEffect {
    data class LaunchCamera(val outputUri: String) : PagesUiEffect
    data class NavigateToScan(val photoUri: String, val pageUris: List<String>) : PagesUiEffect
    data class NavigateToDetails(val pdfUri: String) : PagesUiEffect
    data object NavigateBack : PagesUiEffect
    data class ShowError(val message: UiText) : PagesUiEffect
}
