package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.domain.result.mapError
import com.applications.toms.misdocsseguros.feature.library.domain.error.UpdateDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository

class UpdateDocumentUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<UpdateDocumentError> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return Result.Failure(UpdateDocumentError.EmptyName)
        return repository.updateDocument(id, trimmedName, categoryId).mapError { UpdateDocumentError.Storage(it) }
    }
}
