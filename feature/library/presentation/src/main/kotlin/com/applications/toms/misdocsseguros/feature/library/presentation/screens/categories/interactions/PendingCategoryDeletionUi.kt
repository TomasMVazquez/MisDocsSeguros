package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class PendingCategoryDeletionUi(
    val id: Long,
    val name: String,
    val documentCount: Int,
    val isDeleting: Boolean = false,
)
