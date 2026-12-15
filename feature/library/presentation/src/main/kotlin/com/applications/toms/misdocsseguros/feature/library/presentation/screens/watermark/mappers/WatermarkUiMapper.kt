package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.mappers

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkDocumentUi

/** In the order the ids came in, skipping documents that were deleted meanwhile. */
internal fun List<Document>.toWatermarkDocuments(ids: List<String>, resolvePath: (String) -> String?): List<WatermarkDocumentUi> {
    val byId = associateBy { it.id.value }
    return ids.mapNotNull { id -> byId[id]?.let { WatermarkDocumentUi(it.id.value, it.name, resolvePath(it.filePath)) } }
}
