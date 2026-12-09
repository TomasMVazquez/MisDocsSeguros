package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface CategoriesUiEffect {
    data object NavigateBack : CategoriesUiEffect
    data class ShowError(val message: UiText) : CategoriesUiEffect
}
