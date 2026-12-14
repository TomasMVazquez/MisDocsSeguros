package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ConfirmCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.FinishScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakePdfComposer
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.ScanPageUi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class PagesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val first = "content://captures/camera/page_1.jpg"
    private val second = "content://captures/camera/page_2.jpg"
    private val newPhoto = "content://captures/camera/photo_1.jpg"
    private val pdfUri = "content://captures/camera/pdf_1.pdf"
    private val store = FakeCameraCaptureStore().apply { urisWithContent += listOf(first, second, newPhoto) }
    private val composer = FakePdfComposer()

    private fun viewModel(
        pages: List<String> = listOf(first, second),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ) = PagesViewModel(
        pageUris = pages,
        savedStateHandle = savedStateHandle,
        prepareCameraCapture = PrepareCameraCaptureUseCase(store),
        confirmCameraCapture = ConfirmCameraCaptureUseCase(store),
        discardCameraCapture = DiscardCameraCaptureUseCase(store),
        finishScan = FinishScanUseCase(composer, store),
        discardScan = DiscardScanUseCase(store),
    )

    @Test
    fun `given two scanned pages, when the screen opens, then they are listed in capture order and numbered from one`() = runTest {
        // When
        val state = viewModel().uiState.value

        // Then
        assertEquals(listOf(ScanPageUi(first, first, 1), ScanPageUi(second, second, 2)), state.pages)
        assertFalse(state.isWorking)
        assertFalse(state.isDiscardDialogVisible)
    }

    @Test
    fun `given the pages screen, when adding another page, then the camera opens on a fresh target without asking for permission`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            // When
            viewModel.onAction(PagesUiAction.OnAddPageClick)

            // Then
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())
        }
    }

    @Test
    fun `given the camera is already opening, when adding another page again, then no second photo target is made`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnAddPageClick)

            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `given no room for the photo, when adding another page, then an error is shown and the pages stay`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Failure(DataError.Local.DISK_FULL)

        viewModel.effects.test {
            // When
            viewModel.onAction(PagesUiAction.OnAddPageClick)

            // Then
            assertEquals(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)), awaitItem())
        }
        assertEquals(2, viewModel.uiState.value.pages.size)
    }

    @Test
    fun `given the camera was opened, when the photo is taken, then the corners screen opens for it carrying the pages so far`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnPhotoTaken(success = true))

            // Then
            assertEquals(PagesUiEffect.NavigateToScan(newPhoto, listOf(first, second)), awaitItem())
        }
    }

    @Test
    fun `given the camera was opened, when the user cancels it, then the pending photo is discarded and the pages stay intact`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnPhotoTaken(success = false))

            // Then
            expectNoEvents()
        }
        assertEquals(listOf(newPhoto), store.discarded)
        assertEquals(2, viewModel.uiState.value.pages.size)
    }

    @Test
    fun `given the camera left an empty file, when the photo is reported taken, then nothing opens and the pages stay`() = runTest {
        // Given
        val viewModel = viewModel()
        store.urisWithContent -= newPhoto
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnPhotoTaken(success = true))

            // Then
            expectNoEvents()
        }
        assertEquals(2, viewModel.uiState.value.pages.size)
    }

    @Test
    fun `given the app was killed while the camera was open, when the screen is recreated and the photo arrives, then the corners screen still opens for it`() = runTest {
        // Given
        val handle = SavedStateHandle()
        store.createResult = Result.Success(newPhoto)
        val original = viewModel(savedStateHandle = handle)
        original.effects.test {
            original.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())
        }
        val recreated = viewModel(savedStateHandle = handle)

        recreated.effects.test {
            // When
            recreated.onAction(PagesUiAction.OnPhotoTaken(success = true))

            // Then
            assertEquals(PagesUiEffect.NavigateToScan(newPhoto, listOf(first, second)), awaitItem())
        }
    }

    @Test
    fun `given the camera app is missing, when it fails to launch, then an error is shown and the pending photo is discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnCameraLaunchFailed)

            // Then
            assertEquals(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)), awaitItem())
        }
        assertEquals(listOf(newPhoto), store.discarded)
    }

    @Test
    fun `given the camera permission was revoked, when adding a page, then the scan is discarded and the screen goes back`() = runTest {
        // Given
        val viewModel = viewModel()
        store.createResult = Result.Success(newPhoto)

        viewModel.effects.test {
            viewModel.onAction(PagesUiAction.OnAddPageClick)
            assertEquals(PagesUiEffect.LaunchCamera(newPhoto), awaitItem())

            // When
            viewModel.onAction(PagesUiAction.OnCameraPermissionRevoked)

            // Then
            assertEquals(PagesUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(setOf(newPhoto, first, second), store.discarded.toSet())
    }

    @Test
    fun `given two pages, when finishing, then one pdf is made from them in order and details open with it`() = runTest {
        // Given
        val viewModel = viewModel()
        composer.result = Result.Success(pdfUri)

        viewModel.effects.test {
            // When
            viewModel.onAction(PagesUiAction.OnFinishClick)

            // Then
            assertEquals(PagesUiEffect.NavigateToDetails(pdfUri), awaitItem())
        }
        assertEquals(listOf(listOf<PdfPage>(PdfPage.File(first), PdfPage.File(second))), composer.calls)
        assertEquals(setOf(first, second), store.discarded.toSet())
    }

    @Test
    fun `given the pdf can't be made, when finishing, then the error is shown, the pages stay and finishing can be retried`() = runTest {
        // Given
        val viewModel = viewModel()
        composer.result = Result.Failure(ComposePdfError.OutOfMemory)

        viewModel.effects.test {
            // When
            viewModel.onAction(PagesUiAction.OnFinishClick)

            // Then
            assertEquals(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.pdf_selection_error)), awaitItem())
            assertFalse(viewModel.uiState.value.isWorking)
            assertEquals(2, viewModel.uiState.value.pages.size)
            assertTrue(store.discarded.isEmpty())

            // And retrying works once the composer recovers
            composer.result = Result.Success(pdfUri)
            viewModel.onAction(PagesUiAction.OnFinishClick)
            assertEquals(PagesUiEffect.NavigateToDetails(pdfUri), awaitItem())
        }
    }

    @Test
    fun `given the pdf is being made, when acting again, then taps are ignored and only one pdf is made`() = runTest {
        // Given
        val viewModel = viewModel()
        composer.gate = CompletableDeferred()
        viewModel.onAction(PagesUiAction.OnFinishClick)
        assertTrue(viewModel.uiState.value.isWorking)

        // When
        viewModel.onAction(PagesUiAction.OnFinishClick)
        viewModel.onAction(PagesUiAction.OnAddPageClick)
        viewModel.onAction(PagesUiAction.OnBackClick)

        // Then
        assertEquals(1, composer.calls.size)
        assertFalse(viewModel.uiState.value.isDiscardDialogVisible)
    }

    @Test
    fun `given the pages screen, when going back, then the user is asked before the pages are lost`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(PagesUiAction.OnBackClick)

        // Then
        assertTrue(viewModel.uiState.value.isDiscardDialogVisible)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given the discard question, when choosing to keep scanning, then the dialog closes and the pages stay`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(PagesUiAction.OnBackClick)

        // When
        viewModel.onAction(PagesUiAction.OnDiscardDismiss)

        // Then
        assertFalse(viewModel.uiState.value.isDiscardDialogVisible)
        assertEquals(2, viewModel.uiState.value.pages.size)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given the discard question, when confirming, then every page is removed and the screen goes back`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(PagesUiAction.OnBackClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(PagesUiAction.OnDiscardConfirm)

            // Then
            assertEquals(PagesUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(listOf(first, second), store.discarded)
    }

    @Test
    fun `given the system cleared a page while the app was dead, when the screen opens, then that page is dropped and the rest are renumbered`() = runTest {
        // Given
        store.urisWithContent -= first

        // When
        val state = viewModel().uiState.value

        // Then
        assertEquals(listOf(ScanPageUi(second, second, 1)), state.pages)
    }

    @Test
    fun `given the system cleared every page, when the screen opens, then it goes back to the library`() = runTest {
        // Given
        store.urisWithContent.clear()

        // When
        val viewModel = viewModel()

        // Then
        viewModel.effects.test { assertEquals(PagesUiEffect.NavigateBack, awaitItem()) }
    }
}
