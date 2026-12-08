package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.domain.result.mapError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ImportDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository

class ImportDocumentUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, ImportDocumentError> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return Result.Failure(ImportDocumentError.EmptyName)
        return repository.importDocument(source, trimmedName, categoryId)
            .mapError { ImportDocumentError.Storage(it) }
    }
}
