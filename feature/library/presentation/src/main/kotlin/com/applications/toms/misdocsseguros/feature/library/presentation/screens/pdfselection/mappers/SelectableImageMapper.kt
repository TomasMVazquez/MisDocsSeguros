package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.mappers

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.SelectableImageUi

/** Only images can become pages; [order] holds the chosen ids in the order they were tapped. */
internal fun List<Document>.toSelectableImages(
    order: List<String>,
    resolvePath: (String) -> String?,
): List<SelectableImageUi> = filter { it.type == DocumentType.IMAGE }.map { document ->
    SelectableImageUi(
        id = document.id.value,
        name = document.name,
        thumbnailPath = resolvePath(document.filePath),
        position = order.indexOf(document.id.value).takeIf { it >= 0 }?.plus(1),
    )
}
