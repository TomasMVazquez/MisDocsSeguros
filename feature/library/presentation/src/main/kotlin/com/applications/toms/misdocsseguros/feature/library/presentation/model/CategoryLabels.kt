package com.applications.toms.misdocsseguros.feature.library.presentation.model

import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

fun Category.label(): UiText = when (this) {
    is Category.Predefined -> renamedTo?.let(UiText::DynamicString) ?: type.label()
    is Category.Custom -> UiText.DynamicString(name)
}

fun PredefinedCategory.label(): UiText = UiText.StringResource(labelRes())

@StringRes
private fun PredefinedCategory.labelRes(): Int = when (this) {
    PredefinedCategory.IDENTITY -> CoreUiR.string.category_identity
    PredefinedCategory.WORK -> CoreUiR.string.category_work
    PredefinedCategory.VEHICLE -> CoreUiR.string.category_vehicle
    PredefinedCategory.HEALTH -> CoreUiR.string.category_health
    PredefinedCategory.OTHER -> CoreUiR.string.category_other
}
