package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.time.Instant

@JvmInline
value class DocumentId(val value: String)

enum class DocumentType { IMAGE, PDF }

data class Document(
    val id: DocumentId,
    val name: String,
    val categoryId: CategoryId,
    val type: DocumentType,
    /** Relative to the app's private files directory, never an absolute path. */
    val filePath: String,
    val createdAt: Instant,
)
