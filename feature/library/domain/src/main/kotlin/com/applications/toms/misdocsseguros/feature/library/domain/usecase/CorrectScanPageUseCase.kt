package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector

/** Every page goes through the corrector, even one that covers its whole photo, because that is where the photo is turned upright. */
class CorrectScanPageUseCase(
    private val corrector: PerspectiveCorrector,
    private val store: CameraCaptureStore,
) {
    suspend operator fun invoke(page: ScanPage): Result<String, ScanError> {
        val corrected = corrector.correct(page)
        if (corrected is Result.Success) store.discard(page.imageUri)
        return corrected
    }
}
