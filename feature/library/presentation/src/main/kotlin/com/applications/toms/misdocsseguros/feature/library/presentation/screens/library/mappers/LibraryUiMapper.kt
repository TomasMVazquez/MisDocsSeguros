package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.CategoryFilterUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi

internal fun Document.toCardUi(category: Category, thumbnailPath: String?): DocumentCardUi =
    DocumentCardUi(
        id = id.value,
        name = name,
        categoryLabel = category.label(),
        createdAt = createdAt,
        thumbnailPath = thumbnailPath,
        isViewable = when (type) {
            DocumentType.IMAGE -> true
            DocumentType.PDF -> false
        },
    )

internal fun InspectSourceError.toUiText(): UiText = when (this) {
    InspectSourceError.UnreadablePdf -> UiText.StringResource(R.string.import_error_pdf)
    is InspectSourceError.Storage -> UiText.StringResource(R.string.import_error_unreadable_file)
}

/** «All» first, then the categories in the order they arrive; [selectedId] null selects «All». */
internal fun List<Category>.toFilters(selectedId: Long?): List<CategoryFilterUi> =
    listOf(CategoryFilterUi(null, UiText.StringResource(R.string.library_filter_all), isSelected = selectedId == null)) +
        map { CategoryFilterUi(it.id.value, it.label(), isSelected = it.id.value == selectedId) }
