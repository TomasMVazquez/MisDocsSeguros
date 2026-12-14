package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanSession
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector

/**
 * Every page goes through the corrector, even one that covers its whole photo, because that is where
 * the photo is turned upright. The photos are removed only once the PDF exists, so a failure leaves
 * the user able to try again.
 */
class ScanDocumentUseCase(
    private val corrector: PerspectiveCorrector,
    private val composer: PdfComposer,
    private val store: CameraCaptureStore,
) {
    suspend operator fun invoke(session: ScanSession): Result<String, ScanError> {
        if (session.pages.isEmpty()) return Result.Failure(ScanError.Unreadable)
        val correctedUris = mutableListOf<String>()
        for (page in session.pages) {
            when (val corrected = corrector.correct(page)) {
                is Result.Success -> correctedUris += corrected.data
                is Result.Failure -> {
                    correctedUris.forEach(store::discard)
                    return Result.Failure(corrected.error)
                }
            }
        }
        val composed = composer.compose(correctedUris.map { PdfPage.File(it) })
        correctedUris.forEach(store::discard)
        return when (composed) {
            is Result.Success -> {
                session.pages.forEach { store.discard(it.imageUri) }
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
