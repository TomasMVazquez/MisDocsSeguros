package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    /** Newest first. */
    fun observeDocuments(): Flow<List<Document>>

    /** Copies the source into the app's storage and saves it; on failure nothing is left behind. */
    suspend fun importDocument(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, DataError.Local>

    suspend fun inspectSource(source: ImportSource): Result<SourceInfo, InspectSourceError>

    /** NOT_FOUND when the row or its file is missing or unreadable; PERMISSION_DENIED if its path escapes storage. */
    suspend fun openDocument(id: DocumentId): Result<DocumentFile, DataError.Local>

    /** Removes the file first and then the row, so a failure never leaves a file the user can't see; a missing document counts as deleted. */
    suspend fun deleteDocument(id: DocumentId): EmptyResult<DataError.Local>

    /** Changes only the name and the category; NOT_FOUND when the document no longer exists. */
    suspend fun updateDocument(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<DataError.Local>
}
