package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CorrectScanPageUseCaseTest {

    private val corrector = FakePerspectiveCorrector()
    private val store = FakeCameraCaptureStore()
    private val useCase = CorrectScanPageUseCase(corrector, store)

    private val page = ScanPage("content://captures/1.jpg", QuadMath.default())

    @Test
    fun `given a page, when correcting it, then the straightened image comes back and the photo is removed`() = runTest {
        // When
        val result = useCase(page)

        // Then
        assertEquals(Result.Success("content://captures/1.jpg.corrected"), result)
        assertEquals(listOf(page.imageUri), store.discarded)
    }

    @Test
    fun `given a page that covers the whole photo, when correcting it, then it is still straightened so it comes out upright`() = runTest {
        // Given
        val whole = ScanPage("content://captures/2.jpg", Quad.FULL)

        // When
        useCase(whole)

        // Then
        assertEquals(listOf(whole), corrector.calls)
    }

    @Test
    fun `given the correction fails, when correcting the page, then the error comes back and the photo is kept to try again`() = runTest {
        // Given
        corrector.failures[page.imageUri] = ScanError.OutOfMemory

        // When
        val result = useCase(page)

        // Then
        assertEquals(Result.Failure(ScanError.OutOfMemory), result)
        assertTrue(store.discarded.isEmpty())
    }
}
