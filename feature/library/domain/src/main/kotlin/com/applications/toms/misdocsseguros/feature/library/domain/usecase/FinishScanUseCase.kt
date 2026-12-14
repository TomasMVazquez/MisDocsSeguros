package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer

/** The pages are removed only once the PDF exists, so a failure leaves the user able to try again. */
class FinishScanUseCase(
    private val composer: PdfComposer,
    private val store: CameraCaptureStore,
) {
    suspend operator fun invoke(pageUris: List<String>): Result<String, ScanError> {
        if (pageUris.isEmpty()) return Result.Failure(ScanError.Unreadable)
        return when (val composed = composer.compose(pageUris.map { PdfPage.File(it) })) {
            is Result.Success -> {
                pageUris.forEach(store::discard)
                Result.Success(composed.data)
            }
            is Result.Failure -> Result.Failure(composed.error.toScanError())
        }
    }

    private fun ComposePdfError.toScanError(): ScanError = when (this) {
        ComposePdfError.NoPages, ComposePdfError.Unreadable -> ScanError.Unreadable
        ComposePdfError.OutOfMemory -> ScanError.OutOfMemory
        is ComposePdfError.Storage -> ScanError.Storage(error)
    }
}
