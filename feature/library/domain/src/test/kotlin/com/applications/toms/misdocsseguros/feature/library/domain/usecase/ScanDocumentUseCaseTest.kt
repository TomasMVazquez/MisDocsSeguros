package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanSession
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanDocumentUseCaseTest {

    private val corrector = FakePerspectiveCorrector()
    private val composer = FakePdfComposer()
    private val store = FakeCameraCaptureStore()
    private val useCase = ScanDocumentUseCase(corrector, composer, store)

    private val first = ScanPage("content://captures/1.jpg", QuadMath.default())
    private val second = ScanPage("content://captures/2.jpg", Quad.FULL)

    @Test
    fun `given a one page session, when scanning, then the corrected page becomes the pdf and every temporary image is removed`() = runTest {
        // Given
        composer.result = Result.Success("content://captures/scan.pdf")

        // When
        val result = useCase(ScanSession().append(first))

        // Then
        assertEquals(Result.Success("content://captures/scan.pdf"), result)
        assertEquals(listOf(listOf<PdfPage>(PdfPage.File("content://captures/1.jpg.corrected"))), composer.calls)
        assertEquals(setOf("content://captures/1.jpg.corrected", "content://captures/1.jpg"), store.discarded.toSet())
    }

    @Test
    fun `given a page whose quad covers the whole photo, when scanning, then it is still straightened so the page comes out upright`() = runTest {
        // When
        useCase(ScanSession().append(second))

        // Then
        assertEquals(listOf(second), corrector.calls)
    }

    @Test
    fun `given a session with two pages, when scanning, then the pdf has one page per photo in the order they were added`() = runTest {
        // When
        useCase(ScanSession().append(first).append(second))

        // Then
        assertEquals(
            listOf<PdfPage>(PdfPage.File("content://captures/1.jpg.corrected"), PdfPage.File("content://captures/2.jpg.corrected")),
            composer.calls.single(),
        )
    }

    @Test
    fun `given the correction of a page fails, when scanning, then the error comes back, no pdf is made and the photos are kept`() = runTest {
        // Given
        corrector.failures[second.imageUri] = ScanError.Unreadable

        // When
        val result = useCase(ScanSession().append(first).append(second))

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
        assertTrue(composer.calls.isEmpty())
        assertEquals(listOf("content://captures/1.jpg.corrected"), store.discarded)
    }

    @Test
    fun `given the pdf can't be composed, when scanning, then the error is translated, the photos are kept and the corrected pages are removed`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.OutOfMemory)

        // When
        val result = useCase(ScanSession().append(first))

        // Then
        assertEquals(Result.Failure(ScanError.OutOfMemory), result)
        assertEquals(listOf("content://captures/1.jpg.corrected"), store.discarded)
    }

    @Test
    fun `given the composer has no room to write, when scanning, then the storage error is kept`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.Storage(DataError.Local.DISK_FULL))

        // When
        val result = useCase(ScanSession().append(first))

        // Then
        assertEquals(Result.Failure(ScanError.Storage(DataError.Local.DISK_FULL)), result)
    }

    @Test
    fun `given an empty session, when scanning, then it fails as unreadable without calling anyone`() = runTest {
        // When
        val result = useCase(ScanSession())

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
        assertTrue(corrector.calls.isEmpty())
        assertTrue(composer.calls.isEmpty())
    }
}
