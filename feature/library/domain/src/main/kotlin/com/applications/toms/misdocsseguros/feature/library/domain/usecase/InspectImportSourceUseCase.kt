package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.domain.result.map
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportCandidate
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository

class InspectImportSourceUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(source: ImportSource): Result<ImportCandidate, InspectSourceError> =
        repository.inspectSource(source).map { info ->
            ImportCandidate(type = info.type, suggestedName = info.displayName?.let(::withoutExtension))
        }

    private fun withoutExtension(fileName: String): String? =
        fileName.substringBeforeLast('.').trim().ifEmpty { null }
}
