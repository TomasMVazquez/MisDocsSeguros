package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

class SweepCameraCapturesUseCase(private val store: CameraCaptureStore) {
    suspend operator fun invoke(keepUri: String?) = store.discardAllExcept(keepUri)
}
