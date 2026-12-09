package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import java.text.Normalizer

class SearchDocumentsByNameUseCase {
    operator fun invoke(documents: List<Document>, query: String): List<Document> {
        val wanted = query.normalizedForSearch()
        if (wanted.isEmpty()) return documents
        return documents.filter { wanted in it.name.normalizedForSearch() }
    }

    private fun String.normalizedForSearch(): String =
        Normalizer.normalize(trim(), Normalizer.Form.NFD)
            .replace(DIACRITICAL_MARKS, "")
            .lowercase()

    private companion object {
        val DIACRITICAL_MARKS = Regex("\\p{Mn}+")
    }
}
