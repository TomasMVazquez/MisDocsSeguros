package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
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
}
