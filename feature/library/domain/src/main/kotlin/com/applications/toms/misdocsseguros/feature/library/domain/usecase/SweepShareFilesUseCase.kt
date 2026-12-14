package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore

class SweepShareFilesUseCase(private val store: ShareFileStore) {
    suspend operator fun invoke() = store.clearAll()
}
