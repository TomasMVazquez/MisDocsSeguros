package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.domain.result.map
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.mapper.documentTypeForMimeType
import com.applications.toms.misdocsseguros.feature.library.data.mapper.extensionForMimeType
import com.applications.toms.misdocsseguros.feature.library.data.mapper.toDomain
import com.applications.toms.misdocsseguros.feature.library.data.mapper.toEntity
import com.applications.toms.misdocsseguros.feature.library.data.source.DocumentSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfInspector
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlin.time.Clock
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomDocumentRepository(
    private val documentDao: DocumentDao,
    private val fileStorage: FileStorage,
    private val sourceReader: DocumentSourceReader,
    private val pdfInspector: PdfInspector,
    private val idGenerator: DocumentIdGenerator,
    private val clock: Clock,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : DocumentRepository {

    override fun observeDocuments(): Flow<List<Document>> =
        documentDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun inspectSource(source: ImportSource): Result<SourceInfo, InspectSourceError> {
        val inspected = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val type = documentTypeForMimeType(sourceReader.mimeType(source.uri))
                val readable = type != DocumentType.PDF || pdfInspector.isReadable(source.uri)
                Triple(type, sourceReader.displayName(source.uri), readable)
            }
        }
        if (inspected is Result.Failure) return Result.Failure(InspectSourceError.Storage(inspected.error))
        val (type, displayName, readable) = (inspected as Result.Success).data
        if (!readable) return Result.Failure(InspectSourceError.UnreadablePdf)
        return Result.Success(SourceInfo(type, displayName))
    }

    override suspend fun importDocument(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, DataError.Local> {
        val metadata = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) { sourceReader.sizeInBytes(source.uri) to sourceReader.mimeType(source.uri) }
        }
        if (metadata is Result.Failure) return Result.Failure(metadata.error)
        val (size, mimeType) = (metadata as Result.Success).data
        if (size != null && !fileStorage.hasSpaceFor(size + size / SPACE_MARGIN_DIVISOR)) {
            return Result.Failure(DataError.Local.DISK_FULL)
        }

        val id = idGenerator.next()
        val filePath = "$DOCUMENTS_DIR/$id.${extensionForMimeType(mimeType)}$ENCRYPTED_SUFFIX"
        // Copy to a temporary name first so an interrupted copy never looks like a saved document.
        val partialPath = "$filePath$PARTIAL_SUFFIX"
        var rowInserted = false
        try {
            val copied = fileStorage.copyFrom(partialPath) { sourceReader.open(source.uri) }
            if (copied is Result.Failure) return Result.Failure(copied.error)
            val moved = fileStorage.move(partialPath, filePath)
            if (moved is Result.Failure) {
                fileStorage.delete(partialPath)
                return Result.Failure(moved.error)
            }

            val document = Document(
                id = DocumentId(id),
                name = name,
                categoryId = categoryId,
                type = documentTypeForMimeType(mimeType),
                filePath = filePath,
                createdAt = clock.now(),
            )
            val inserted = withContext(dispatchers.io) {
                safeLocalCall(errorReporter) {
                    documentDao.insert(document.toEntity())
                    rowInserted = true
                }
            }
            if (inserted is Result.Failure) {
                fileStorage.delete(filePath)
                return Result.Failure(inserted.error)
            }
            return Result.Success(document)
        } catch (e: CancellationException) {
            // Leaving the screen mid-save must not leave an orphan copy the user can neither see nor delete.
            if (!rowInserted) {
                withContext(NonCancellable) {
                    fileStorage.delete(partialPath)
                    fileStorage.delete(filePath)
                }
            }
            throw e
        }
    }

    override suspend fun openDocument(id: DocumentId): Result<DocumentFile, DataError.Local> {
        val row = withContext(dispatchers.io) { safeLocalCall(errorReporter) { documentDao.findById(id.value) } }
        if (row is Result.Failure) return Result.Failure(row.error)
        val document = (row as Result.Success).data?.toDomain() ?: return Result.Failure(DataError.Local.NOT_FOUND)
        // PDFs need a seekable plain file for PdfRenderer; images are decrypted by Coil in memory.
        if (document.type != DocumentType.PDF) {
            val path = fileStorage.pathOf(document.filePath) ?: return Result.Failure(DataError.Local.PERMISSION_DENIED)
            val exists = withContext(dispatchers.io) { fileStorage.exists(document.filePath) }
            if (!exists) return Result.Failure(DataError.Local.NOT_FOUND)
            return Result.Success(DocumentFile(document, path))
        }
        return fileStorage.readablePath(document.filePath).map { path -> DocumentFile(document, path) }
    }

    override suspend fun deleteDocument(id: DocumentId): EmptyResult<DataError.Local> {
        val row = withContext(dispatchers.io) { safeLocalCall(errorReporter) { documentDao.findById(id.value) } }
        if (row is Result.Failure) return Result.Failure(row.error)
        val filePath = (row as Result.Success).data?.filePath ?: return Result.Success(Unit)
        // File before row: if the row went first, a failed file delete would leave a copy nobody can see or remove.
        val fileDeleted = fileStorage.delete(filePath)
        if (fileDeleted is Result.Failure) return fileDeleted
        // Once the file is gone, leaving now would keep a card whose document no longer exists.
        return withContext(NonCancellable + dispatchers.io) {
            fileStorage.delete("$filePath$PARTIAL_SUFFIX")
            safeLocalCall(errorReporter) {
                documentDao.deleteById(id.value)
                Unit
            }
        }
    }

    override suspend fun updateDocument(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<DataError.Local> {
        val updatedRows = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) { documentDao.updateNameAndCategory(id.value, name, categoryId.value) }
        }
        return when (updatedRows) {
            is Result.Failure -> Result.Failure(updatedRows.error)
            is Result.Success -> if (updatedRows.data == 0) Result.Failure(DataError.Local.NOT_FOUND) else Result.Success(Unit)
        }
    }

    private companion object {
        const val DOCUMENTS_DIR = "documents"
        const val PARTIAL_SUFFIX = ".part"
        const val ENCRYPTED_SUFFIX = ".enc"

        /** Free space must cover the file plus 10 %, so the phone is not left completely full. */
        const val SPACE_MARGIN_DIVISOR = 10
    }
}
