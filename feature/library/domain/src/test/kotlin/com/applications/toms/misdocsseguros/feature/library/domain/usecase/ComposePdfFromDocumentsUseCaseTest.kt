package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComposePdfFromDocumentsUseCaseTest {

    private val composer = FakePdfComposer()
    private val useCase = ComposePdfFromDocumentsUseCase(composer)

    @Test
    fun `given no images, when composing, then there are no pages and the composer is not called`() = runTest {
        // When
        val result = useCase(emptyList())

        // Then
        assertEquals(Result.Failure(ComposePdfError.NoPages), result)
        assertTrue(composer.calls.isEmpty())
    }

    @Test
    fun `given chosen images, when composing, then the composer gets one library page per image in the chosen order`() = runTest {
        // When
        val result = useCase(listOf(DocumentId("b"), DocumentId("a")))

        // Then
        assertEquals(
            listOf(listOf(PdfPage.LibraryImage(DocumentId("b")), PdfPage.LibraryImage(DocumentId("a")))),
            composer.calls,
        )
        assertEquals(Result.Success("content://captures/pdf.pdf"), result)
    }

    @Test
    fun `given the composer fails, when composing, then its error comes back unchanged`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.Unreadable)

        // When
        val result = useCase(listOf(DocumentId("a")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Unreadable), result)
    }
}
