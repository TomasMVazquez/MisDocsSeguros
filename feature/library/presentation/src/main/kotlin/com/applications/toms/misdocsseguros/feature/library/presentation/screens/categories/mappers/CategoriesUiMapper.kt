package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.mappers

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.CreateCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.model.iconRes
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi

internal fun Category.toRowUi(): CategoryRowUi = CategoryRowUi(id = id.value, label = label(), icon = iconRes())

internal fun CreateCategoryError.Rejected.toUiText(): UiText = when (this) {
    CreateCategoryError.Blank -> UiText.StringResource(R.string.category_name_required)
    CreateCategoryError.Duplicate -> UiText.StringResource(R.string.category_name_duplicate)
}
