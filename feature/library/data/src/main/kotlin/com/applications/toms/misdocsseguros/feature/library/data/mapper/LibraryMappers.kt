package com.applications.toms.misdocsseguros.feature.library.data.mapper

import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import kotlin.time.Instant

fun DocumentEntity.toDomain(): Document = Document(
    id = DocumentId(id),
    name = name,
    categoryId = CategoryId(categoryId),
    type = DocumentType.valueOf(type),
    filePath = filePath,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
)

fun Document.toEntity(): DocumentEntity = DocumentEntity(
    id = id.value,
    name = name,
    categoryId = categoryId.value,
    type = type.name,
    filePath = filePath,
    createdAt = createdAt.toEpochMilliseconds(),
)

/** Null for rows that are neither a known predefined category nor a complete own one. */
fun CategoryEntity.toDomainOrNull(): Category? =
    if (predefinedKey != null) {
        PredefinedCategory.entries.firstOrNull { it.name == predefinedKey }?.let { Category.Predefined(CategoryId(id), it, renamedTo = name) }
    } else {
        val icon = CategoryIcon.entries.firstOrNull { it.name == iconKey }
        if (name != null && icon != null) Category.Custom(CategoryId(id), name, icon) else null
    }

fun documentTypeForMimeType(mimeType: String?): DocumentType =
    if (mimeType == PDF_MIME_TYPE) DocumentType.PDF else DocumentType.IMAGE

/** File extension for the copied file, from the MIME type the picker reports. */
fun extensionForMimeType(mimeType: String?): String = when (mimeType) {
    "image/jpeg" -> "jpg"
    "image/png" -> "png"
    "image/webp" -> "webp"
    "image/heic" -> "heic"
    "image/heif" -> "heif"
    "image/gif" -> "gif"
    PDF_MIME_TYPE -> "pdf"
    else -> "img"
}

private const val PDF_MIME_TYPE = "application/pdf"
