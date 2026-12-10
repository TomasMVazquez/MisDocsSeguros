package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory

sealed interface CategoriesUiAction {
    data object OnBackClick : CategoriesUiAction
    data object OnCreateClick : CategoriesUiAction
    data object OnDialogDismiss : CategoriesUiAction
    data object OnSaveConfirm : CategoriesUiAction
    data class OnCategoryMenuClick(val id: Long) : CategoriesUiAction
    data object OnCategoryMenuDismiss : CategoriesUiAction
    data class OnRenameClick(val id: Long) : CategoriesUiAction
    data class OnDeleteClick(val id: Long) : CategoriesUiAction
    data object OnDeleteConfirm : CategoriesUiAction
    data object OnDeleteDismiss : CategoriesUiAction
    data class OnCategoryMoved(val id: Long, val toIndex: Int) : CategoriesUiAction
    data class OnNameChanged(val value: String) : CategoriesUiAction
    data class OnIconSelected(val icon: CategoryIcon) : CategoriesUiAction

    /** The predefined names in the phone's language, to reject a name that repeats one. */
    data class OnPredefinedNamesResolved(val names: Map<PredefinedCategory, String>) : CategoriesUiAction
}
