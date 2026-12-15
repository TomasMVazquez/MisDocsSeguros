package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDocumentRepository : DocumentRepository {
    val documents = MutableStateFlow<List<Document>>(emptyList())
    var importError: DataError.Local? = null
    var inspectResult: Result<SourceInfo, InspectSourceError> = Result.Success(SourceInfo(DocumentType.IMAGE, null))
    val importCalls = mutableListOf<Triple<ImportSource, String, CategoryId>>()

    override fun observeDocuments(): Flow<List<Document>> = documents

    override suspend fun importDocument(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, DataError.Local> {
        importCalls += Triple(source, name, categoryId)
        importError?.let { return Result.Failure(it) }
        val document = Document(
            id = DocumentId("doc-${importCalls.size}"),
            name = name,
            categoryId = categoryId,
            type = DocumentType.IMAGE,
            filePath = "documents/doc-${importCalls.size}.jpg",
            createdAt = Instant.fromEpochMilliseconds(0),
        )
        documents.value = listOf(document) + documents.value
        return Result.Success(document)
    }

    override suspend fun inspectSource(source: ImportSource): Result<SourceInfo, InspectSourceError> = inspectResult

    var openResult: Result<DocumentFile, DataError.Local> = Result.Failure(DataError.Local.NOT_FOUND)
    val openCalls = mutableListOf<DocumentId>()

    override suspend fun openDocument(id: DocumentId): Result<DocumentFile, DataError.Local> {
        openCalls += id
        return openResult
    }

    var deleteResult: EmptyResult<DataError.Local> = Result.Success(Unit)
    val deleteCalls = mutableListOf<DocumentId>()

    override suspend fun deleteDocument(id: DocumentId): EmptyResult<DataError.Local> {
        deleteCalls += id
        return deleteResult
    }

    var updateResult: EmptyResult<DataError.Local> = Result.Success(Unit)
    val updateCalls = mutableListOf<Triple<DocumentId, String, CategoryId>>()

    override suspend fun updateDocument(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<DataError.Local> {
        updateCalls += Triple(id, name, categoryId)
        return updateResult
    }
}
