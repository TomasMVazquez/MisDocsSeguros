package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon

@Immutable
data class CreateCategoryDialogUi(
    val name: String = "",
    val icon: CategoryIcon = CategoryIcon.entries.first(),
    val error: UiText? = null,
    val isSaving: Boolean = false,
)
