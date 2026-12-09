package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.UpdateDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateDocumentUseCaseTest {

    private val repository = FakeDocumentRepository()
    private val updateDocument = UpdateDocumentUseCase(repository)

    @Test
    fun `given a new name and category, when updating the document, then the repository gets them and success comes back`() = runTest {
        // Given
        val id = DocumentId("abc")

        // When
        val result = updateDocument(id, "Pasaporte", CategoryId(2))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(Triple(id, "Pasaporte", CategoryId(2))), repository.updateCalls)
    }

    @Test
    fun `given a name with surrounding spaces, when updating the document, then the repository gets it trimmed`() = runTest {
        // Given
        val id = DocumentId("abc")

        // When
        updateDocument(id, "  Pasaporte  ", CategoryId(2))

        // Then
        assertEquals("Pasaporte", repository.updateCalls.single().second)
    }

    @Test
    fun `given an empty or blank name, when updating the document, then EmptyName comes back and nothing is saved`() = runTest {
        // Given
        val blankNames = listOf("", "   ")

        // When
        val results = blankNames.map { updateDocument(DocumentId("abc"), it, CategoryId(2)) }

        // Then
        assertTrue(results.all { it == Result.Failure(UpdateDocumentError.EmptyName) })
        assertTrue(repository.updateCalls.isEmpty())
    }

    @Test
    fun `given the repository fails, when updating the document, then the storage error comes back wrapped`() = runTest {
        // Given
        repository.updateResult = Result.Failure(DataError.Local.NOT_FOUND)

        // When
        val result = updateDocument(DocumentId("abc"), "Pasaporte", CategoryId(2))

        // Then
        assertEquals(Result.Failure(UpdateDocumentError.Storage(DataError.Local.NOT_FOUND)), result)
    }
}
