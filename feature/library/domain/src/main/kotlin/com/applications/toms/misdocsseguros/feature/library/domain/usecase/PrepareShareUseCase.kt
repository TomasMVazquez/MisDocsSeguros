package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFileNames
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore
import kotlinx.coroutines.flow.first

class PrepareShareUseCase(
    private val repository: DocumentRepository,
    private val store: ShareFileStore,
) {
    /** All or nothing: when one copy fails, the ones already made are removed. Files come back in library order. */
    suspend operator fun invoke(ids: Set<DocumentId>, watermark: Watermark? = null): Result<List<ShareFile>, DataError.Local> {
        val inLibrary = repository.observeDocuments().first()
        val documents = inLibrary.filter { it.id in ids }
        if (documents.size != ids.size) return Result.Failure(DataError.Local.NOT_FOUND)
        val names = ShareFileNames.of(documents)
        val files = mutableListOf<ShareFile>()
        documents.forEachIndexed { index, document ->
            when (val copy = store.prepare(document, names[index])) {
                is Result.Success -> files += ShareFile(copy.data, names[index], ShareFileNames.mimeTypeOf(document))
                is Result.Failure -> {
                    store.clearAll()
                    return Result.Failure(copy.error)
                }
            }
        }
        return Result.Success(files)
    }
}
