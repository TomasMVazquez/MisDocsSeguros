package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

class DiscardScanUseCase(private val store: CameraCaptureStore) {
    operator fun invoke(pageUris: List<String>): Unit = TODO("TDD RED")
}
