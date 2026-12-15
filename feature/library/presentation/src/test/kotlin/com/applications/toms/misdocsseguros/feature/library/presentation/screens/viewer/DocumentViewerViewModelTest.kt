package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ReleaseDocumentFileUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeShareFileStore
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.ViewerContent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DocumentViewerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDocumentRepository()
    private val shareStore = FakeShareFileStore()
    private val dni = DocumentFile(document("abc", "DNI", categoryId = 1, createdAtMillis = 0), "/data/files/documents/abc.jpg")

    private val contract = DocumentFile(
        document("abc", "Contrato alquiler", categoryId = 2, createdAtMillis = 0).copy(type = DocumentType.PDF, filePath = "documents/abc.pdf"),
        "/data/files/documents/abc.pdf",
    )

    private fun viewModel() = DocumentViewerViewModel(
        "abc",
        OpenDocumentUseCase(repository),
        ReleaseDocumentFileUseCase(object : DocumentFileLocator {
            override fun localPathOf(relativePath: String): String? = null
            override fun discardTemporary(localPath: String) = Unit
        }),
        PrepareShareUseCase(repository, shareStore),
        SweepShareFilesUseCase(shareStore),
    )

    @Test
    fun `given the document is still being read, when the viewer opens, then it shows loading without a name`() = runTest {
        // Given
        repository.openGate = CompletableDeferred()

        // When
        val viewModel = viewModel()

        // Then
        assertEquals(DocumentViewerUiState(), viewModel.uiState.value)
    }

    @Test
    fun `given a saved image, when the viewer opens, then it reads that document and shows the image with its name and the bar`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)

        // When
        val viewModel = viewModel()

        // Then
        assertEquals(listOf(DocumentId("abc")), repository.openCalls)
        assertEquals(
            DocumentViewerUiState(name = "DNI", content = ViewerContent.Image("/data/files/documents/abc.jpg"), areBarsVisible = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `given the file is missing, when the viewer opens, then it shows the error`() = runTest {
        // Given
        repository.openResult = Result.Failure(DataError.Local.NOT_FOUND)

        // When
        val viewModel = viewModel()

        // Then
        assertEquals(ViewerContent.Error, viewModel.uiState.value.content)
    }

    @Test
    fun `given a shown image, when the loader cannot decode it, then the error is shown keeping the name`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnContentLoadFailed)

        // Then
        assertEquals(DocumentViewerUiState(name = "DNI", content = ViewerContent.Error), viewModel.uiState.value)
    }

    @Test
    fun `given a shown image, when tapping it twice, then the bar hides and comes back`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnContentTap)
        val afterFirstTap = viewModel.uiState.value.areBarsVisible
        viewModel.onAction(DocumentViewerUiAction.OnContentTap)

        // Then
        assertFalse(afterFirstTap)
        assertTrue(viewModel.uiState.value.areBarsVisible)
    }

    @Test
    fun `given the viewer, when tapping back, then it navigates back to the library`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentViewerUiAction.OnBackClick)

            // Then
            assertEquals(DocumentViewerUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given a saved PDF, when the viewer opens, then it shows the PDF with its name before knowing the page count`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)

        // When
        val viewModel = viewModel()

        // Then
        assertEquals(
            DocumentViewerUiState(name = "Contrato alquiler", content = ViewerContent.Pdf("/data/files/documents/abc.pdf")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `given a shown PDF, when the screen opens its 24 pages, then the indicator starts at the first of 24`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))

        // Then
        assertEquals(ViewerContent.Pdf("/data/files/documents/abc.pdf", pageCount = 24, currentPage = 0), viewModel.uiState.value.content)
    }

    @Test
    fun `given a shown PDF, when it turns out to have no pages, then the error is shown keeping the name`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 0))

        // Then
        assertEquals(DocumentViewerUiState(name = "Contrato alquiler", content = ViewerContent.Error), viewModel.uiState.value)
    }

    @Test
    fun `given an opened PDF, when scrolling to the second page, then the current page is the second`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))

        // When
        viewModel.onAction(DocumentViewerUiAction.OnCurrentPageChanged(index = 1))

        // Then
        assertEquals(ViewerContent.Pdf("/data/files/documents/abc.pdf", pageCount = 24, currentPage = 1), viewModel.uiState.value.content)
    }

    @Test
    fun `given a shown image, when a page change arrives, then the content does not change`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnCurrentPageChanged(index = 1))

        // Then
        assertEquals(ViewerContent.Image("/data/files/documents/abc.jpg"), viewModel.uiState.value.content)
    }

    @Test
    fun `given an opened PDF, when the renderer cannot read it, then the error is shown keeping the name and the bar`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnContentTap)

        // When
        viewModel.onAction(DocumentViewerUiAction.OnContentLoadFailed)

        // Then
        assertEquals(DocumentViewerUiState(name = "Contrato alquiler", content = ViewerContent.Error), viewModel.uiState.value)
    }

    @Test
    fun `given an opened PDF, when a page is zoomed in and back out, then the bars hide and come back`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))

        // When
        viewModel.onAction(DocumentViewerUiAction.OnPageZoomChanged(isZoomed = true))
        val whileZoomed = viewModel.uiState.value.areBarsVisible
        viewModel.onAction(DocumentViewerUiAction.OnPageZoomChanged(isZoomed = false))

        // Then
        assertFalse(whileZoomed)
        assertTrue(viewModel.uiState.value.areBarsVisible)
    }

    @Test
    fun `given a shown image, when a page count arrives, then the content does not change`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))

        // Then
        assertEquals(ViewerContent.Image("/data/files/documents/abc.jpg"), viewModel.uiState.value.content)
    }

    @Test
    fun `given a PDF read up to page 8, when the screen opens it again after a rotation, then it keeps page 8`() = runTest {
        // Given
        repository.openResult = Result.Success(contract)
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))
        viewModel.onAction(DocumentViewerUiAction.OnCurrentPageChanged(index = 7))

        // When
        viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount = 24))

        // Then
        assertEquals(ViewerContent.Pdf("/data/files/documents/abc.pdf", pageCount = 24, currentPage = 7), viewModel.uiState.value.content)
    }

    private suspend fun showDni() {
        repository.openResult = Result.Success(dni)
        repository.documents.emit(listOf(dni.document))
    }

    @Test
    fun `given an image on screen, when sharing, then one share launches with that document's copy`() = runTest {
        // Given
        showDni()
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentViewerUiAction.OnShareClick)
            viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

            // Then
            assertEquals(
                DocumentViewerUiEffect.LaunchShare(listOf(ShareFile("content://share/DNI.jpg", "DNI.jpg", "image/jpeg"))),
                awaitItem(),
            )
        }
        assertFalse(viewModel.uiState.value.isPreparingShare)
    }

    @Test
    fun `given an image on screen, when pressing share, then the options sheet opens and nothing is prepared yet`() = runTest {
        // Given
        showDni()
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)

        // Then
        assertTrue(viewModel.uiState.value.isShareOptionsVisible)
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given the options sheet, when choosing with watermark, then it goes to the watermark screen with this document and the sheet closes`() = runTest {
        // Given
        showDni()
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentViewerUiAction.OnShareWithWatermarkClick)

            // Then
            assertEquals(DocumentViewerUiEffect.NavigateToWatermark("abc"), awaitItem())
        }
        assertFalse(viewModel.uiState.value.isShareOptionsVisible)
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given the options sheet, when dismissing it, then it closes without sharing`() = runTest {
        // Given
        showDni()
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareOptionsDismiss)

        // Then
        assertFalse(viewModel.uiState.value.isShareOptionsVisible)
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given a viewer that could not open the file, when pressing share, then no sheet opens`() = runTest {
        // Given
        repository.openResult = Result.Failure(DataError.Local.NOT_FOUND)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)

        // Then
        assertFalse(viewModel.uiState.value.isShareOptionsVisible)
    }

    @Test
    fun `given a copy that fails, when sharing, then the error shows and sharing can be tried again`() = runTest {
        // Given
        showDni()
        shareStore.failure = DataError.Local.DISK_FULL
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentViewerUiAction.OnShareClick)
            viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

            // Then
            assertEquals(DocumentViewerUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_share_error)), awaitItem())
        }
        assertFalse(viewModel.uiState.value.isPreparingShare)
    }

    @Test
    fun `given a viewer that could not open the file, when sharing, then nothing is prepared`() = runTest {
        // Given
        repository.openResult = Result.Failure(DataError.Local.NOT_FOUND)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

        // Then
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given the copy being prepared, when pressing share again, then it prepares once and shows progress`() = runTest {
        // Given
        showDni()
        shareStore.gate = CompletableDeferred()
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

        // Then
        assertTrue(viewModel.uiState.value.isPreparingShare)
        shareStore.gate!!.complete(Unit)
        assertEquals(1, shareStore.prepared.size)
    }

    @Test
    fun `given the copy being prepared, when tapping back, then it stays`() = runTest {
        // Given
        showDni()
        shareStore.gate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentViewerUiAction.OnBackClick)

            // Then
            expectNoEvents()
        }
        shareStore.gate!!.complete(Unit)
    }

    @Test
    fun `given a share was launched, when the screen resumes, then the shared copies are swept once`() = runTest {
        // Given
        showDni()
        val viewModel = viewModel()
        viewModel.onAction(DocumentViewerUiAction.OnShareClick)
        viewModel.onAction(DocumentViewerUiAction.OnShareAsIsClick)

        // When
        viewModel.onAction(DocumentViewerUiAction.OnShareLaunched)
        viewModel.onAction(DocumentViewerUiAction.OnScreenResumed)
        viewModel.onAction(DocumentViewerUiAction.OnScreenResumed)

        // Then
        assertEquals(1, shareStore.clearCalls)
    }

    @Test
    fun `given no share was launched, when the screen resumes, then nothing is swept`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnScreenResumed)

        // Then
        assertEquals(0, shareStore.clearCalls)
    }
}
