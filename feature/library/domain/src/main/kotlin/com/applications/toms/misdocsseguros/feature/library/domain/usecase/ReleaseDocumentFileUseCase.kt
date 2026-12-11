package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator

class ReleaseDocumentFileUseCase(private val locator: DocumentFileLocator) {
    operator fun invoke(localPath: String) = locator.discardTemporary(localPath)
}
