package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportCandidate
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InspectImportSourceUseCaseTest {

    private val source = ImportSource("content://downloads/7")
    private val repository = FakeDocumentRepository()
    private val inspect = InspectImportSourceUseCase(repository)

    @Test
    fun `given a readable PDF, when inspecting it, then the file name without extension is suggested`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, "Contrato alquiler.pdf"))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.PDF, "Contrato alquiler")), result)
    }

    @Test
    fun `given a name with several dots, when inspecting it, then only the last extension is removed`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.IMAGE, "foto.final.jpg"))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.IMAGE, "foto.final")), result)
    }

    @Test
    fun `given a name with spaces around it, when inspecting it, then the suggestion is trimmed`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, "  Nómina noviembre .pdf"))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.PDF, "Nómina noviembre")), result)
    }

    @Test
    fun `given no file name, when inspecting it, then nothing is suggested`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, null))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.PDF, null)), result)
    }

    @Test
    fun `given a name that is only an extension, when inspecting it, then nothing is suggested`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, ".pdf"))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.PDF, null)), result)
    }

    @Test
    fun `given a name without extension, when inspecting it, then the whole name is suggested`() = runTest {
        // Given
        repository.inspectResult = Result.Success(SourceInfo(DocumentType.IMAGE, "DNI"))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Success(ImportCandidate(DocumentType.IMAGE, "DNI")), result)
    }

    @Test
    fun `given an unreadable PDF, when inspecting it, then the error is returned as is`() = runTest {
        // Given
        repository.inspectResult = Result.Failure(InspectSourceError.UnreadablePdf)

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Failure(InspectSourceError.UnreadablePdf), result)
    }

    @Test
    fun `given a storage error, when inspecting it, then the error is returned as is`() = runTest {
        // Given
        repository.inspectResult = Result.Failure(InspectSourceError.Storage(DataError.Local.PERMISSION_DENIED))

        // When
        val result = inspect(source)

        // Then
        assertEquals(Result.Failure(InspectSourceError.Storage(DataError.Local.PERMISSION_DENIED)), result)
    }
}
