package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenDocumentUseCaseTest {

    private val repository = FakeDocumentRepository()
    private val openDocument = OpenDocumentUseCase(repository)

    @Test
    fun `given a saved document with its file, when opening it, then the document and its readable path come back`() = runTest {
        // Given
        val document = Document(DocumentId("abc"), "DNI", CategoryId(1), DocumentType.IMAGE, "documents/abc.jpg", Instant.fromEpochMilliseconds(0))
        val file = DocumentFile(document, "/data/files/documents/abc.jpg")
        repository.openResult = Result.Success(file)

        // When
        val result = openDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Success(file), result)
        assertEquals(listOf(DocumentId("abc")), repository.openCalls)
    }

    @Test
    fun `given the file is missing, when opening the document, then the storage error comes back unchanged`() = runTest {
        // Given
        repository.openResult = Result.Failure(DataError.Local.NOT_FOUND)

        // When
        val result = openDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }
}
