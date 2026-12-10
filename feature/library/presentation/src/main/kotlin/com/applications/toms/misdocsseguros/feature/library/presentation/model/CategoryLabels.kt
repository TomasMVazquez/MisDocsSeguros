package com.applications.toms.misdocsseguros.feature.library.presentation.model

import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory

fun Category.label(): UiText = when (this) {
    is Category.Predefined -> renamedTo?.let(UiText::DynamicString) ?: type.label()
    is Category.Custom -> UiText.DynamicString(name)
}

fun PredefinedCategory.label(): UiText = UiText.StringResource(labelRes())

@StringRes
private fun PredefinedCategory.labelRes(): Int = when (this) {
    PredefinedCategory.IDENTITY -> R.string.category_identity
    PredefinedCategory.WORK -> R.string.category_work
    PredefinedCategory.VEHICLE -> R.string.category_vehicle
    PredefinedCategory.HEALTH -> R.string.category_health
    PredefinedCategory.OTHER -> R.string.category_other
}
