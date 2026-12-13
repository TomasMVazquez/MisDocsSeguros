package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakePhotoCropper
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CropPhotoUseCaseTest {

    private val cropper = FakePhotoCropper()
    private val useCase = CropPhotoUseCase(cropper)

    @Test
    fun `given the frame covers the whole photo, when cropping, then the same uri comes back and nothing is rewritten`() = runTest {
        // Given
        val source = "content://captures/photo.jpg"

        // When
        val result = useCase(source, CropRect.FULL)

        // Then
        assertEquals(Result.Success(source), result)
        assertTrue(cropper.calls.isEmpty())
    }

    @Test
    fun `given a smaller frame, when cropping, then the cropper receives the photo and the frame and its new uri comes back`() = runTest {
        // Given
        val rect = CropRect(0.1f, 0.2f, 0.8f, 0.9f)
        cropper.result = Result.Success("content://captures/new.jpg")

        // When
        val result = useCase("content://captures/photo.jpg", rect)

        // Then
        assertEquals(listOf("content://captures/photo.jpg" to rect), cropper.calls)
        assertEquals(Result.Success("content://captures/new.jpg"), result)
    }

    @Test
    fun `given the cropper fails, when cropping, then its error comes back unchanged`() = runTest {
        // Given
        cropper.result = Result.Failure(CropPhotoError.OutOfMemory)

        // When
        val result = useCase("content://captures/photo.jpg", CropRect(0f, 0f, 0.5f, 0.5f))

        // Then
        assertEquals(Result.Failure(CropPhotoError.OutOfMemory), result)
    }
}
