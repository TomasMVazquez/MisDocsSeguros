package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer

class ComposePdfFromDocumentsUseCase(private val composer: PdfComposer) {
    suspend operator fun invoke(imageIds: List<DocumentId>): Result<String, ComposePdfError> {
        if (imageIds.isEmpty()) return Result.Failure(ComposePdfError.NoPages)
        return composer.compose(imageIds.map(PdfPage::LibraryImage))
    }
}
