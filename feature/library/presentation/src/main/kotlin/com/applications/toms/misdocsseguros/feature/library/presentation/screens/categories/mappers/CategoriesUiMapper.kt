package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.mappers

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.model.iconRes
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi

internal fun Category.toRowUi(deleteBlockedReason: UiText?, index: Int, count: Int): CategoryRowUi =
    CategoryRowUi(
        id = id.value,
        label = label(),
        icon = iconRes(),
        deleteBlockedReason = deleteBlockedReason,
        moveUpAvailable = index > 0,
        moveDownAvailable = index < count - 1,
        position = index + 1,
        count = count,
    )

internal fun SaveCategoryError.Rejected.toUiText(): UiText = when (this) {
    SaveCategoryError.Blank -> UiText.StringResource(R.string.category_name_required)
    SaveCategoryError.Duplicate -> UiText.StringResource(R.string.category_name_duplicate)
}

internal fun Category.isOther(): Boolean = this is Category.Predefined && type == PredefinedCategory.OTHER
