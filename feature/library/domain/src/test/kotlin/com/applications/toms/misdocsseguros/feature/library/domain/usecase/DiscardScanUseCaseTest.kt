package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCameraCaptureStore
import org.junit.Assert.assertEquals
import org.junit.Test

class DiscardScanUseCaseTest {

    private val store = FakeCameraCaptureStore()

    @Test
    fun `given scanned pages, when discarding the scan, then every page is removed`() {
        // Given
        val pages = listOf("content://captures/1.jpg", "content://captures/2.jpg")

        // When
        DiscardScanUseCase(store)(pages)

        // Then
        assertEquals(pages, store.discarded)
    }
}
