package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore

class PrepareShareUseCase(
    private val repository: DocumentRepository,
    private val store: ShareFileStore,
) {
    suspend operator fun invoke(ids: Set<DocumentId>): Result<List<ShareFile>, DataError.Local> = TODO("TDD RED")
}
