package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon

/** [editingId] is the category being renamed; null when the dialog creates a new one. */
@Immutable
data class CategoryDialogUi(
    val editingId: Long? = null,
    val name: String = "",
    val icon: CategoryIcon = CategoryIcon.entries.first(),
    val canPickIcon: Boolean = true,
    val error: UiText? = null,
    val isSaving: Boolean = false,
) {
    val canClearName: Boolean get() = name.isNotEmpty()
}
