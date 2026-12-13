package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropEdge
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CropPhotoUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakePhotoCropper
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class CropViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val photoUri = "content://captures/camera/photo_1.jpg"
    private val cropper = FakePhotoCropper()
    private val captureStore = FakeCameraCaptureStore()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = CropViewModel(
        photoUri = photoUri,
        savedStateHandle = savedStateHandle,
        cropPhoto = CropPhotoUseCase(cropper),
        discardCameraCapture = DiscardCameraCaptureUseCase(captureStore),
    )

    @Test
    fun `given a photo just taken, when the screen opens, then the frame covers all of it and says so`() = runTest {
        // When
        val state = viewModel().uiState.value

        // Then
        assertEquals(photoUri, state.photoUri)
        assertEquals(0f, state.frame.left, 0f)
        assertEquals(1f, state.frame.right, 0f)
        assertEquals(100, state.frame.widthPercent)
        assertEquals(100, state.frame.heightPercent)
        assertFalse(state.isSaving)
    }

    @Test
    fun `given the full frame, when dragging the top left corner, then the frame shrinks and announces its new size`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.2f, 0.1f))

        // Then
        val frame = viewModel.uiState.value.frame
        assertEquals(0.2f, frame.left, 0.0001f)
        assertEquals(0.1f, frame.top, 0.0001f)
        assertEquals(80, frame.widthPercent)
        assertEquals(90, frame.heightPercent)
    }

    @Test
    fun `given the full frame, when dragging past the minimum size, then it keeps 10 percent of the side`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.Right, -2f, 0f))

        // Then
        assertEquals(10, viewModel.uiState.value.frame.widthPercent)
    }

    @Test
    fun `given the full frame, when nudging the left edge inwards, then the frame loses one step of width`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(CropUiAction.OnNudge(CropEdge.Left, -CropMath.NUDGE_STEP))

        // Then
        assertEquals(95, viewModel.uiState.value.frame.widthPercent)
    }

    @Test
    fun `given a dragged frame, when the screen is recreated, then the frame is restored`() = runTest {
        // Given
        val handle = SavedStateHandle()
        viewModel(handle).onAction(CropUiAction.OnHandleDrag(CropHandle.Bottom, 0f, -0.3f))

        // When
        val restored = viewModel(handle).uiState.value

        // Then
        assertEquals(70, restored.frame.heightPercent)
    }

    @Test
    fun `given a dragged frame, when tapping crop, then the photo and the frame go to the cropper and details open with the new photo`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.5f, 0.5f))
        cropper.result = Result.Success("content://captures/camera/photo_2.jpg")

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnCropClick)

            // Then
            assertEquals(CropUiEffect.NavigateToDetails("content://captures/camera/photo_2.jpg"), awaitItem())
        }
        assertEquals(listOf(photoUri to CropRect(0.5f, 0.5f, 1f, 1f)), cropper.calls)
    }

    @Test
    fun `given an untouched frame, when tapping crop, then details open with the same photo and nothing is rewritten`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnCropClick)

            // Then
            assertEquals(CropUiEffect.NavigateToDetails(photoUri), awaitItem())
        }
        assertTrue(cropper.calls.isEmpty())
    }

    @Test
    fun `given a dragged frame, when tapping skip, then details open with the whole photo and nothing is cropped or discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.5f, 0.5f))

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnSkipClick)

            // Then
            assertEquals(CropUiEffect.NavigateToDetails(photoUri), awaitItem())
        }
        assertTrue(cropper.calls.isEmpty())
        assertTrue(captureStore.discarded.isEmpty())
    }

    @Test
    fun `given the crop is running, when it hasn't finished, then the screen shows saving and ignores other taps`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.5f, 0.5f))
        cropper.gate = CompletableDeferred()

        // When
        viewModel.onAction(CropUiAction.OnCropClick)
        viewModel.onAction(CropUiAction.OnCropClick)
        viewModel.onAction(CropUiAction.OnCancelClick)

        // Then
        assertTrue(viewModel.uiState.value.isSaving)
        assertEquals(1, cropper.calls.size)
        assertTrue(captureStore.discarded.isEmpty())
    }

    @Test
    fun `given the crop fails, when tapping crop, then the notice shows and the frame and skip stay available`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.5f, 0.5f))
        cropper.result = Result.Failure(CropPhotoError.OutOfMemory)

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnCropClick)

            // Then
            assertEquals(CropUiEffect.ShowError(UiText.StringResource(CoreUiR.string.crop_error)), awaitItem())
            viewModel.onAction(CropUiAction.OnSkipClick)
            assertEquals(CropUiEffect.NavigateToDetails(photoUri), awaitItem())
        }
        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals(50, viewModel.uiState.value.frame.widthPercent)
    }

    @Test
    fun `given a storage failure, when tapping crop, then it shows the same notice`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CropUiAction.OnHandleDrag(CropHandle.TopLeft, 0.5f, 0.5f))
        cropper.result = Result.Failure(CropPhotoError.Storage(DataError.Local.DISK_FULL))

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnCropClick)

            // Then
            assertEquals(CropUiEffect.ShowError(UiText.StringResource(CoreUiR.string.crop_error)), awaitItem())
        }
    }

    @Test
    fun `given the crop screen, when cancelling, then the photo is discarded and the screen closes`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnCancelClick)

            // Then
            assertEquals(CropUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(photoUri), captureStore.discarded)
    }

    @Test
    fun `given the photo can't be loaded, when the screen reports it, then the crop closes and nothing is left behind`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CropUiAction.OnPhotoLoadFailed)

            // Then
            assertEquals(CropUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(photoUri), captureStore.discarded)
    }
}
