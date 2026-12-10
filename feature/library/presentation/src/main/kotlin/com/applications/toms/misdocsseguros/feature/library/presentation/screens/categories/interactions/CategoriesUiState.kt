package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class CategoriesUiState(
    val categories: List<CategoryRowUi> = emptyList(),
    val dialog: CategoryDialogUi? = null,
    val menuCategoryId: Long? = null,
    val pendingDeletion: PendingCategoryDeletionUi? = null,
)
