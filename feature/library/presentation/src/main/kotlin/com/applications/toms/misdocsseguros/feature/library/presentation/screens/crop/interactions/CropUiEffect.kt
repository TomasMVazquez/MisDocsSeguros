package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface CropUiEffect {
    data class NavigateToDetails(val photoUri: String) : CropUiEffect
    data object NavigateBack : CropUiEffect
    data class ShowError(val message: UiText) : CropUiEffect
}
