package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

class DiscardCameraCaptureUseCase(private val store: CameraCaptureStore) {
    operator fun invoke(uri: String) = store.discard(uri)
}
