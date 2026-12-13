package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCameraCaptureStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraCaptureUseCasesTest {

    private val store = FakeCameraCaptureStore()

    @Test
    fun `given the store can create a file, when preparing a capture, then the target uri comes back`() = runTest {
        // Given
        store.createResult = Result.Success("content://captures/a.jpg")

        // When
        val result = PrepareCameraCaptureUseCase(store)()

        // Then
        assertEquals(Result.Success("content://captures/a.jpg"), result)
    }

    @Test
    fun `given the store can't create a file, when preparing a capture, then the storage error comes back unchanged`() = runTest {
        // Given
        store.createResult = Result.Failure(DataError.Local.DISK_FULL)

        // When
        val result = PrepareCameraCaptureUseCase(store)()

        // Then
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), result)
    }

    @Test
    fun `given the camera wrote the photo, when confirming the capture, then it is accepted and kept`() = runTest {
        // Given
        store.contentByUri["content://captures/a.jpg"] = true

        // When
        val accepted = ConfirmCameraCaptureUseCase(store)("content://captures/a.jpg")

        // Then
        assertTrue(accepted)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given the camera left the file empty, when confirming the capture, then it is rejected and the file is discarded`() = runTest {
        // Given
        store.contentByUri["content://captures/a.jpg"] = false

        // When
        val accepted = ConfirmCameraCaptureUseCase(store)("content://captures/a.jpg")

        // Then
        assertFalse(accepted)
        assertEquals(listOf("content://captures/a.jpg"), store.discarded)
    }

    @Test
    fun `given a captured photo, when discarding it, then the store removes that uri`() {
        // When
        DiscardCameraCaptureUseCase(store)("content://captures/a.jpg")

        // Then
        assertEquals(listOf("content://captures/a.jpg"), store.discarded)
    }

    @Test
    fun `given leftovers and a capture in progress, when sweeping, then the store keeps only the capture in progress`() = runTest {
        // When
        SweepCameraCapturesUseCase(store)(keepUri = "content://captures/b.jpg")

        // Then
        assertEquals(listOf<String?>("content://captures/b.jpg"), store.sweptKeeping)
    }
}
