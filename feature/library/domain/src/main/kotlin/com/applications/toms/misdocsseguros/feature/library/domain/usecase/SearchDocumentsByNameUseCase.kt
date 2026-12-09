package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document

class SearchDocumentsByNameUseCase {
    operator fun invoke(documents: List<Document>, query: String): List<Document> = TODO("TDD RED")
}
