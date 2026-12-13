package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

/** Some cameras report success without writing the photo; that capture is thrown away. */
class ConfirmCameraCaptureUseCase(private val store: CameraCaptureStore) {
    suspend operator fun invoke(uri: String): Boolean {
        val written = store.hasContent(uri)
        if (!written) store.discard(uri)
        return written
    }
}
