package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.CategoryFilterUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

internal fun Document.toCardUi(category: Category, thumbnailPath: String?, isSelected: Boolean?): DocumentCardUi =
    DocumentCardUi(
        id = id.value,
        name = name,
        categoryLabel = category.label(),
        createdAt = createdAt,
        thumbnailPath = thumbnailPath,
        isSelected = isSelected,
    )

internal fun InspectSourceError.toUiText(): UiText = when (this) {
    InspectSourceError.UnreadablePdf -> UiText.StringResource(CoreUiR.string.import_error_pdf)
    is InspectSourceError.Storage -> UiText.StringResource(CoreUiR.string.import_error_unreadable_file)
}

/** «All» first, then the categories in the order they arrive; [selectedId] null selects «All». */
internal fun List<Category>.toFilters(selectedId: Long?): List<CategoryFilterUi> =
    listOf(CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = selectedId == null)) +
        map { CategoryFilterUi(it.id.value, it.label(), isSelected = it.id.value == selectedId) }
