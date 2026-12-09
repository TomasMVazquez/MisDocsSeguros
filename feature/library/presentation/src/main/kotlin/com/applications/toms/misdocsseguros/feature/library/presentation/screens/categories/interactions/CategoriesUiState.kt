package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class CategoriesUiState(
    val predefined: List<CategoryRowUi> = emptyList(),
    val custom: List<CategoryRowUi> = emptyList(),
    val createDialog: CreateCategoryDialogUi? = null,
)
