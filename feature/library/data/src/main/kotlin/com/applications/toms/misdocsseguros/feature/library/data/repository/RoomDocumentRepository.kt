package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.source.DocumentSourceReader
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow

class RoomDocumentRepository(
    private val documentDao: DocumentDao,
    private val fileStorage: FileStorage,
    private val sourceReader: DocumentSourceReader,
    private val idGenerator: DocumentIdGenerator,
    private val clock: Clock,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : DocumentRepository {

    override fun observeDocuments(): Flow<List<Document>> = TODO("TDD RED")

    override suspend fun importDocument(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, DataError.Local> = TODO("TDD RED")
}
