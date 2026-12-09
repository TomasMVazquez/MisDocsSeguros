package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository

class DeleteDocumentUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: DocumentId): EmptyResult<DataError.Local> = repository.deleteDocument(id)
}
