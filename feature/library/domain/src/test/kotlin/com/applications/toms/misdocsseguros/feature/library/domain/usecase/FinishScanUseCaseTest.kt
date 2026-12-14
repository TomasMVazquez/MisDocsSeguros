package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinishScanUseCaseTest {

    private val composer = FakePdfComposer()
    private val store = FakeCameraCaptureStore()
    private val useCase = FinishScanUseCase(composer, store)

    private val pages = listOf("content://captures/1.jpg", "content://captures/2.jpg", "content://captures/3.jpg")

    @Test
    fun `given three pages, when finishing, then one pdf has a page per image in order and the images are removed`() = runTest {
        // Given
        composer.result = Result.Success("content://captures/scan.pdf")

        // When
        val result = useCase(pages)

        // Then
        assertEquals(Result.Success("content://captures/scan.pdf"), result)
        assertEquals(listOf(pages.map { PdfPage.File(it) }), composer.calls)
        assertEquals(pages.toSet(), store.discarded.toSet())
    }

    @Test
    fun `given the pdf can't be composed, when finishing, then the error is translated and the pages are kept to try again`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.OutOfMemory)

        // When
        val result = useCase(pages)

        // Then
        assertEquals(Result.Failure(ScanError.OutOfMemory), result)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given the composer has no room to write, when finishing, then the storage error is kept`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.Storage(DataError.Local.DISK_FULL))

        // When
        val result = useCase(pages)

        // Then
        assertEquals(Result.Failure(ScanError.Storage(DataError.Local.DISK_FULL)), result)
    }

    @Test
    fun `given an unreadable page, when finishing, then it fails as unreadable`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.Unreadable)

        // When
        val result = useCase(pages)

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
    }

    @Test
    fun `given no pages, when finishing, then it fails as unreadable without calling the composer`() = runTest {
        // When
        val result = useCase(emptyList())

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
        assertTrue(composer.calls.isEmpty())
    }
}
