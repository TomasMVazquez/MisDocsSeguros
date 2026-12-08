package com.applications.toms.misdocsseguros.feature.library.data.mapper

import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document

fun DocumentEntity.toDomain(): Document = TODO("TDD RED")

fun Document.toEntity(): DocumentEntity = TODO("TDD RED")

/** Null for rows the domain does not model yet (the user's own categories, HU-16). */
fun CategoryEntity.toDomainOrNull(): Category? = TODO("TDD RED")

/** File extension for the copied file, from the MIME type the picker reports. */
fun extensionForMimeType(mimeType: String?): String = TODO("TDD RED")
