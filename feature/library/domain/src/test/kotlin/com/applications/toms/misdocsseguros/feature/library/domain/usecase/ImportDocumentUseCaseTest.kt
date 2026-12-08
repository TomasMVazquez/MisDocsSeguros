package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ImportDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportDocumentUseCaseTest {

    private val source = ImportSource("content://media/picker/0/42")
    private val categoryId = CategoryId(5)

    @Test
    fun `given an empty name, when importing, then it fails with EmptyName and storage is not touched`() = runTest {
        // Given
        val repository = FakeDocumentRepository()
        val useCase = ImportDocumentUseCase(repository)

        // When
        val result = useCase(source, "", categoryId)

        // Then
        assertEquals(Result.Failure(ImportDocumentError.EmptyName), result)
        assertTrue(repository.importCalls.isEmpty())
    }

    @Test
    fun `given a name with only spaces, when importing, then it fails with EmptyName`() = runTest {
        // Given
        val repository = FakeDocumentRepository()
        val useCase = ImportDocumentUseCase(repository)

        // When
        val result = useCase(source, "   ", categoryId)

        // Then
        assertEquals(Result.Failure(ImportDocumentError.EmptyName), result)
        assertTrue(repository.importCalls.isEmpty())
    }

    @Test
    fun `given a name with surrounding spaces, when importing, then the trimmed name is saved`() = runTest {
        // Given
        val repository = FakeDocumentRepository()
        val useCase = ImportDocumentUseCase(repository)

        // When
        val result = useCase(source, "  DNI  ", categoryId)

        // Then
        assertEquals("DNI", (result as Result.Success).data.name)
        assertEquals(Triple(source, "DNI", categoryId), repository.importCalls.single())
    }

    @Test
    fun `given the storage is full, when importing, then the storage error is returned`() = runTest {
        // Given
        val repository = FakeDocumentRepository().apply { importError = DataError.Local.DISK_FULL }
        val useCase = ImportDocumentUseCase(repository)

        // When
        val result = useCase(source, "DNI", categoryId)

        // Then
        assertEquals(Result.Failure(ImportDocumentError.Storage(DataError.Local.DISK_FULL)), result)
    }
}
