package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.categoryNameKey

internal fun validateCategoryName(
    trimmedName: String,
    takenNames: List<String>,
): SaveCategoryError.Rejected? = when {
    trimmedName.isEmpty() -> SaveCategoryError.Blank
    categoryNameKey(trimmedName) in takenNames.map(::categoryNameKey) -> SaveCategoryError.Duplicate
    else -> null
}
