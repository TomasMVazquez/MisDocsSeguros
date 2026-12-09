package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteDocumentUseCaseTest {

    private val repository = FakeDocumentRepository()
    private val deleteDocument = DeleteDocumentUseCase(repository)

    @Test
    fun `given a saved document, when deleting it, then the repository deletes that id and success comes back`() = runTest {
        // Given
        repository.deleteResult = Result.Success(Unit)

        // When
        val result = deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(DocumentId("abc")), repository.deleteCalls)
    }

    @Test
    fun `given the file can't be removed, when deleting the document, then the storage error comes back unchanged`() = runTest {
        // Given
        repository.deleteResult = Result.Failure(DataError.Local.PERMISSION_DENIED)

        // When
        val result = deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
    }
}
