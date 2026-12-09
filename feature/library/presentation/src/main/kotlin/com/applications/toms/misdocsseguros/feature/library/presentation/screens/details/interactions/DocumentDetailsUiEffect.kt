package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface DocumentDetailsUiEffect {
    data object NavigateBack : DocumentDetailsUiEffect
    data class ShowError(val message: UiText) : DocumentDetailsUiEffect
}
