package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.nameKey

internal fun validateCategoryName(
    trimmedName: String,
    takenNames: List<String>,
): SaveCategoryError.Rejected? = when {
    trimmedName.isEmpty() -> SaveCategoryError.Blank
    nameKey(trimmedName) in takenNames.map(::nameKey) -> SaveCategoryError.Duplicate
    else -> null
}
