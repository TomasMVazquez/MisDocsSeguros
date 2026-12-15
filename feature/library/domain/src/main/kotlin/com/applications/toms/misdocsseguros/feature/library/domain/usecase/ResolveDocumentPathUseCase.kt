package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator

class ResolveDocumentPathUseCase(private val locator: DocumentFileLocator) {
    operator fun invoke(relativePath: String): String? = locator.localPathOf(relativePath)
}
