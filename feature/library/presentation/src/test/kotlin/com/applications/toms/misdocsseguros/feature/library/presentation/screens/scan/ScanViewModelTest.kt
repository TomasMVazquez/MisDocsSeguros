package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.NudgeDirection
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ScanDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakePerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class ScanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val photoUri = "content://captures/camera/photo_1.jpg"
    private val pdfUri = "content://captures/camera/scan.pdf"
    private val corrector = FakePerspectiveCorrector()
    private val composer = RecordingPdfComposer(pdfUri)
    private val captureStore = FakeCameraCaptureStore()

    private class RecordingPdfComposer(private val uri: String) : PdfComposer {
        var result: Result<String, ComposePdfError> = Result.Success(uri)
        val calls = mutableListOf<List<PdfPage>>()

        override suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError> {
            calls += pages
            return result
        }
    }

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = ScanViewModel(
        photoUri = photoUri,
        savedStateHandle = savedStateHandle,
        scanDocument = ScanDocumentUseCase(corrector, composer, captureStore),
        discardCameraCapture = DiscardCameraCaptureUseCase(captureStore),
    )

    @Test
    fun `given a photo just taken, when the screen opens, then the quad is inset 5 percent and announces 90 percent of both axes`() = runTest {
        // When
        val state = viewModel().uiState.value

        // Then
        assertEquals(photoUri, state.photoUri)
        assertEquals(QuadMath.default(), state.quad)
        assertEquals(90, state.coverageWidthPercent)
        assertEquals(90, state.coverageHeightPercent)
        assertFalse(state.isProcessing)
    }

    @Test
    fun `given the starting quad, when dragging the top left corner, then only it moves`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopLeft, 0.1f, 0.2f))

        // Then
        val quad = viewModel.uiState.value.quad
        assertEquals(0.15f, quad.topLeft.x, 0.0001f)
        assertEquals(0.25f, quad.topLeft.y, 0.0001f)
        assertEquals(QuadMath.default().topRight, quad.topRight)
        assertEquals(QuadMath.default().bottomRight, quad.bottomRight)
        assertEquals(QuadMath.default().bottomLeft, quad.bottomLeft)
    }

    @Test
    fun `given the starting quad, when pulling the right side in, then the share of the width it covers is announced again`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopRight, -0.2f, 0f))
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.BottomRight, -0.2f, 0f))

        // Then
        assertEquals(70, viewModel.uiState.value.coverageWidthPercent)
        assertEquals(90, viewModel.uiState.value.coverageHeightPercent)
    }

    @Test
    fun `given a drag that would break the quad, when dragging, then the quad stays as it was`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopLeft, 0.95f, 0.95f))

        // Then
        assertEquals(QuadMath.default(), viewModel.uiState.value.quad)
    }

    @Test
    fun `given the starting quad, when nudging a corner for TalkBack, then it moves one step that way`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(ScanUiAction.OnNudge(QuadCorner.TopLeft, NudgeDirection.Right))

        // Then
        assertEquals(0.10f, viewModel.uiState.value.quad.topLeft.x, 0.0001f)
    }

    @Test
    fun `given a dragged quad, when the screen is recreated, then the quad is restored`() = runTest {
        // Given
        val handle = SavedStateHandle()
        viewModel(handle).onAction(ScanUiAction.OnCornerDrag(QuadCorner.BottomRight, -0.2f, -0.3f))
        viewModel(handle).onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopRight, -0.2f, 0f))

        // When
        val restored = viewModel(handle).uiState.value

        // Then
        assertEquals(0.75f, restored.quad.bottomRight.x, 0.0001f)
        assertEquals(0.65f, restored.quad.bottomRight.y, 0.0001f)
        assertEquals(70, restored.coverageWidthPercent)
    }

    @Test
    fun `given an adjusted quad, when tapping scan, then the photo and the quad are straightened into a pdf and details open with it`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopLeft, 0.1f, 0.1f))
        val expected = ScanPage(photoUri, viewModel.uiState.value.quad)

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnScanClick)

            // Then
            assertEquals(ScanUiEffect.NavigateToDetails(pdfUri), awaitItem())
        }
        assertEquals(listOf(expected), corrector.calls)
        assertEquals(1, composer.calls.size)
    }

    @Test
    fun `given an adjusted quad, when skipping the correction, then the whole photo is used as the page`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopLeft, 0.1f, 0.1f))

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnSkipClick)

            // Then
            assertEquals(ScanUiEffect.NavigateToDetails(pdfUri), awaitItem())
        }
        assertEquals(listOf(ScanPage(photoUri, Quad.FULL)), corrector.calls)
    }

    @Test
    fun `given the scan fails, when tapping scan, then the error is shown, the screen stays and skip is still available`() = runTest {
        // Given
        val viewModel = viewModel()
        corrector.result = Result.Failure(ScanError.OutOfMemory)

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnScanClick)

            // Then
            assertEquals(ScanUiEffect.ShowError(UiText.StringResource(CoreUiR.string.scan_error)), awaitItem())
            assertFalse(viewModel.uiState.value.isProcessing)
            assertFalse(photoUri in captureStore.discarded)

            // And skipping works once the corrector recovers
            corrector.result = Result.Success("content://captures/camera/corrected.jpg")
            viewModel.onAction(ScanUiAction.OnSkipClick)
            assertEquals(ScanUiEffect.NavigateToDetails(pdfUri), awaitItem())
        }
        assertTrue(photoUri in captureStore.discarded)
    }

    @Test
    fun `given a scan in progress, when acting again, then taps and drags are ignored`() = runTest {
        // Given
        val viewModel = viewModel()
        corrector.gate = CompletableDeferred()
        viewModel.onAction(ScanUiAction.OnScanClick)
        assertTrue(viewModel.uiState.value.isProcessing)
        val before = viewModel.uiState.value.quad

        // When
        viewModel.onAction(ScanUiAction.OnScanClick)
        viewModel.onAction(ScanUiAction.OnCornerDrag(QuadCorner.TopLeft, 0.1f, 0.1f))
        viewModel.onAction(ScanUiAction.OnCancelClick)

        // Then
        assertEquals(before, viewModel.uiState.value.quad)
        assertEquals(1, corrector.calls.size)
        assertTrue(captureStore.discarded.isEmpty())
    }

    @Test
    fun `given the adjustment screen, when cancelling, then the photo is discarded and the screen goes back`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnCancelClick)

            // Then
            assertEquals(ScanUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(photoUri), captureStore.discarded)
    }

    @Test
    fun `given the adjustment screen, when cancelling twice quickly, then it goes back only once`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnCancelClick)
            viewModel.onAction(ScanUiAction.OnCancelClick)

            // Then
            assertEquals(ScanUiEffect.NavigateBack, awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `given the photo is gone, when it fails to load, then the screen goes back and the leftover is discarded`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(ScanUiAction.OnPhotoLoadFailed)

            // Then
            assertEquals(ScanUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(photoUri), captureStore.discarded)
    }
}
