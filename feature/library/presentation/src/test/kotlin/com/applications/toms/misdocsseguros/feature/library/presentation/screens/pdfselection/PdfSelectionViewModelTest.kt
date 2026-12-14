package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ComposePdfFromDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakePdfComposer
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class PdfSelectionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDocumentRepository()
    private val composer = FakePdfComposer()

    private val dni = document("dni", "DNI", categoryId = 1, createdAtMillis = 3)
    private val passport = document("passport", "Pasaporte", categoryId = 1, createdAtMillis = 2)
    private val contract = document("contract", "Contrato", categoryId = 1, createdAtMillis = 1)
    private val manual = document("manual", "Manual", categoryId = 1, createdAtMillis = 4).copy(type = DocumentType.PDF)

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = PdfSelectionViewModel(
        savedStateHandle = savedStateHandle,
        observeDocuments = ObserveDocumentsUseCase(repository),
        composePdf = ComposePdfFromDocumentsUseCase(composer),
        resolveDocumentPath = ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
    )

    @Test
    fun `given a library with images and a pdf, when the screen opens, then only the images are listed with nothing chosen`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(manual, dni, passport))

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(listOf("dni", "passport"), state.images.map { it.id })
            assertTrue(state.images.all { it.position == null })
            assertEquals("/data/files/documents/dni.jpg", state.images.first().thumbnailPath)
            assertEquals(0, state.selectedCount)
            assertFalse(state.canCreate)
        }
    }

    @Test
    fun `given the library has not loaded, when the screen opens, then it is loading`() = runTest {
        // When
        val state = viewModel().uiState.value

        // Then
        assertTrue(state.isLoading)
    }

    @Test
    fun `given images, when tapping them in a chosen order, then each shows its position and creating is enabled`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport, contract))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(PdfSelectionUiAction.OnImageClick("contract"))
            viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
            val state = expectMostRecentItem()

            // Then
            assertEquals(mapOf("dni" to 2, "passport" to null, "contract" to 1), state.images.associate { it.id to it.position })
            assertEquals(2, state.selectedCount)
            assertTrue(state.canCreate)
        }
    }

    @Test
    fun `given three chosen images, when tapping the first one again, then it is cleared and the others renumber`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport, contract))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("passport"))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("contract"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
            val state = expectMostRecentItem()

            // Then
            assertEquals(mapOf("dni" to null, "passport" to 1, "contract" to 2), state.images.associate { it.id to it.position })
        }
    }

    @Test
    fun `given nothing chosen, when asking to create, then nothing is composed`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni))

        // When
        viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

        // Then
        assertTrue(composer.calls.isEmpty())
    }

    @Test
    fun `given chosen images, when creating, then the composer gets them in the chosen order and the details open with the pdf`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport, contract))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("passport"))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))

        viewModel.effects.test {
            // When
            viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

            // Then
            assertEquals(
                listOf(listOf(PdfPage.LibraryImage(DocumentId("passport")), PdfPage.LibraryImage(DocumentId("dni")))),
                composer.calls,
            )
            assertEquals(PdfSelectionUiEffect.NavigateToDetails("content://captures/camera/pdf_1.pdf"), awaitItem())
        }
    }

    @Test
    fun `given the pdf is being made, when it has not finished, then the screen shows progress and a second create is ignored`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>()
        composer.gate = gate
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))

        // When
        viewModel.onAction(PdfSelectionUiAction.OnCreateClick)
        viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

        // Then
        try {
            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertTrue(state.isCreating)
                assertFalse(state.canCreate)
            }
            assertEquals(1, composer.calls.size)
        } finally {
            gate.complete(Unit)
        }
    }

    @Test
    fun `given the pdf is being made, when tapping images or going back, then nothing changes`() = runTest {
        // Given
        composer.gate = CompletableDeferred()
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
        viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(PdfSelectionUiAction.OnImageClick("passport"))
            viewModel.onAction(PdfSelectionUiAction.OnCancelClick)

            // Then
            expectNoEvents()
        }
        viewModel.uiState.test { assertEquals(1, expectMostRecentItem().selectedCount) }
    }

    @Test
    fun `given the composer fails, when creating, then an error is shown and the choice and order are kept`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.OutOfMemory)
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("passport"))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))

        viewModel.effects.test {
            // When
            viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

            // Then
            assertEquals(PdfSelectionUiEffect.ShowError(UiText.StringResource(CoreUiR.string.pdf_selection_error)), awaitItem())
        }
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertFalse(state.isCreating)
            assertEquals(mapOf("dni" to 2, "passport" to 1), state.images.associate { it.id to it.position })
            assertTrue(state.canCreate)
        }
    }

    @Test
    fun `given a failure, when creating again and it works, then the details open`() = runTest {
        // Given
        composer.result = Result.Failure(ComposePdfError.Unreadable)
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
        viewModel.onAction(PdfSelectionUiAction.OnCreateClick)
        composer.result = Result.Success("content://captures/camera/pdf_2.pdf")

        viewModel.effects.test {
            skipItems(1)

            // When
            viewModel.onAction(PdfSelectionUiAction.OnCreateClick)

            // Then
            assertEquals(PdfSelectionUiEffect.NavigateToDetails("content://captures/camera/pdf_2.pdf"), awaitItem())
        }
    }

    @Test
    fun `given a chosen image that is deleted, when the library updates, then it leaves the choice and the rest renumber`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni, passport))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("dni"))
        viewModel.onAction(PdfSelectionUiAction.OnImageClick("passport"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            repository.documents.emit(listOf(passport))
            val state = expectMostRecentItem()

            // Then
            assertEquals(mapOf("passport" to 1), state.images.associate { it.id to it.position })
        }
    }

    @Test
    fun `given the choice was saved before the process died, when reopening, then it is restored`() = runTest {
        // Given
        val handle = SavedStateHandle()
        val first = viewModel(handle)
        repository.documents.emit(listOf(dni, passport))
        first.onAction(PdfSelectionUiAction.OnImageClick("passport"))
        first.onAction(PdfSelectionUiAction.OnImageClick("dni"))

        // When
        val reopened = viewModel(handle)

        // Then
        reopened.uiState.test {
            assertEquals(mapOf("dni" to 2, "passport" to 1), expectMostRecentItem().images.associate { it.id to it.position })
        }
    }

    @Test
    fun `given the selection screen, when cancelling, then it goes back without composing anything`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(PdfSelectionUiAction.OnCancelClick)

            // Then
            assertEquals(PdfSelectionUiEffect.NavigateBack, awaitItem())
        }
        assertTrue(composer.calls.isEmpty())
    }

    @Test
    fun `given an image without a resolvable path, when listing, then it has no thumbnail path`() = runTest {
        // Given
        val viewModel = viewModel()
        repository.documents.emit(listOf(dni.copy(filePath = "../outside.jpg")))

        // Then
        viewModel.uiState.test { assertNull(expectMostRecentItem().images.single().thumbnailPath) }
    }
}
