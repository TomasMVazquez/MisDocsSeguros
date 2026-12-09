package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.nameKey

class SearchDocumentsByNameUseCase {
    operator fun invoke(documents: List<Document>, query: String): List<Document> {
        val wanted = nameKey(query)
        if (wanted.isEmpty()) return documents
        return documents.filter { wanted in nameKey(it.name) }
    }
}
