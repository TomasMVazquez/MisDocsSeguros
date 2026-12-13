package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.mappers

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.CategoryChipUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

internal fun Category.toChipUi(): CategoryChipUi = CategoryChipUi(id = id.value, label = label())

internal fun List<Category>.defaultCategoryId(): Long? =
    (firstOrNull { it is Category.Predefined && it.type == PredefinedCategory.OTHER } ?: firstOrNull())?.id?.value

internal fun DataError.Local.toImportMessage(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.StringResource(CoreUiR.string.import_error_no_space)
    DataError.Local.NOT_FOUND,
    DataError.Local.PERMISSION_DENIED,
    DataError.Local.CORRUPTED,
    DataError.Local.UNKNOWN,
    -> UiText.StringResource(CoreUiR.string.import_error_unreadable)
}
