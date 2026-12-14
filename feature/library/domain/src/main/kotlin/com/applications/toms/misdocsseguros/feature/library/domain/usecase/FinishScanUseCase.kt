package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer

class FinishScanUseCase(
    private val composer: PdfComposer,
    private val store: CameraCaptureStore,
) {
    suspend operator fun invoke(pageUris: List<String>): Result<String, ScanError> = TODO("TDD RED")
}
