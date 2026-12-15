package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText

/** A chip of the category filter row; [categoryId] is null for «All». */
@Immutable
data class CategoryFilterUi(
    val categoryId: Long?,
    val label: UiText,
    val isSelected: Boolean,
)
