package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportCandidate
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository

class InspectImportSourceUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(source: ImportSource): Result<ImportCandidate, InspectSourceError> =
        TODO("TDD RED")
}
