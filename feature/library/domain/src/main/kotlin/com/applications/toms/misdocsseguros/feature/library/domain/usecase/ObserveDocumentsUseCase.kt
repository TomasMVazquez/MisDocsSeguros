package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow

class ObserveDocumentsUseCase(private val repository: DocumentRepository) {
    operator fun invoke(): Flow<List<Document>> = repository.observeDocuments()
}
