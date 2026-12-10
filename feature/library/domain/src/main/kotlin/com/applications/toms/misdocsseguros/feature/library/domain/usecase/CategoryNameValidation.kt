package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.model.nameKey

internal fun validateCategoryName(
    trimmedName: String,
    takenNames: List<String>,
): SaveCategoryError.Rejected? = when {
    trimmedName.isEmpty() -> SaveCategoryError.Blank
    nameKey(trimmedName) in takenNames.map(::nameKey) -> SaveCategoryError.Duplicate
    else -> null
}

/** The names the user sees, in the current language, except the one of [excluding]. */
internal fun List<Category>.visibleNames(
    predefinedNames: Map<PredefinedCategory, String>,
    excluding: CategoryId? = null,
): List<String> = filterNot { it.id == excluding }.mapNotNull { category ->
    when (category) {
        is Category.Custom -> category.name
        is Category.Predefined -> category.renamedTo ?: predefinedNames[category.type]
    }
}
