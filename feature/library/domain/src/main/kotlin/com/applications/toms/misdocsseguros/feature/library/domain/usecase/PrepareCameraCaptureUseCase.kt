package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

class PrepareCameraCaptureUseCase(private val store: CameraCaptureStore) {
    suspend operator fun invoke() = store.createTarget()
}
