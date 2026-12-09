package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon

sealed interface CategoriesUiAction {
    data object OnBackClick : CategoriesUiAction
    data object OnCreateClick : CategoriesUiAction
    data object OnCreateDismiss : CategoriesUiAction
    data object OnCreateConfirm : CategoriesUiAction
    data class OnNameChanged(val value: String) : CategoriesUiAction
    data class OnIconSelected(val icon: CategoryIcon) : CategoriesUiAction

    /** The predefined names in the phone's language, to reject a custom name that repeats one. */
    data class OnPredefinedNamesResolved(val names: List<String>) : CategoriesUiAction
}
