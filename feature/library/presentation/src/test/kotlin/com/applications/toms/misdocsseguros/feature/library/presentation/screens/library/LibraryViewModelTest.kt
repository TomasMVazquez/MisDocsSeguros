package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.PendingDeletionUi
import kotlinx.coroutines.CompletableDeferred
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val documents = FakeDocumentRepository()

    private fun viewModel() = LibraryViewModel(
        ObserveDocumentsUseCase(documents),
        ObserveCategoriesUseCase(FakeCategoryRepository()),
        InspectImportSourceUseCase(documents),
        ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
        DeleteDocumentUseCase(documents),
    )

    @Test
    fun `given documents not loaded yet, when the screen opens, then it shows loading and not the empty state`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = awaitItem()

            // Then
            assertTrue(state.isLoading)
            assertTrue(state.documents.isEmpty())
        }
    }

    @Test
    fun `given no documents, when they load, then the empty library is shown`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(emptyList())

            // Then
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertTrue(state.documents.isEmpty())
        }
    }

    @Test
    fun `given saved documents, when they load, then the cards keep the repository order with their category labels`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(
                listOf(document("b", "DNI", categoryId = 1, createdAtMillis = 2_000), document("a", "Nómina", categoryId = 2, createdAtMillis = 1_000)),
            )

            // Then
            val cards = awaitItem().documents
            assertEquals(listOf("DNI", "Nómina"), cards.map { it.name })
            assertEquals(UiText.StringResource(R.string.category_identity), cards[0].categoryLabel)
            assertEquals(UiText.StringResource(R.string.category_work), cards[1].categoryLabel)
            assertEquals(Instant.fromEpochMilliseconds(2_000), cards[0].createdAt)
        }
    }

    @Test
    fun `given saved documents, when they load, then each card gets the readable path resolved by data`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(listOf(document("b", "DNI", categoryId = 1, createdAtMillis = 2_000)))

            // Then
            assertEquals("/data/files/documents/b.jpg", awaitItem().documents.single().thumbnailPath)
        }
    }

    @Test
    fun `given a document card, when tapping it, then the viewer opens with its id`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentViewer("b"), awaitItem())
        }
    }

    @Test
    fun `given the library, when tapping add, then the add sheet opens and dismissing closes it`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            assertFalse(expectMostRecentItem().isAddSheetVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnAddClick)

            // Then
            assertTrue(expectMostRecentItem().isAddSheetVisible)
            viewModel.onAction(LibraryUiAction.OnAddSheetDismiss)
            assertFalse(expectMostRecentItem().isAddSheetVisible)
        }
    }

    @Test
    fun `given the add sheet, when choosing import from gallery, then the sheet closes and the photo picker launches`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnAddClick)
            assertTrue(expectMostRecentItem().isAddSheetVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnImportFromGalleryClick)

            // Then
            assertFalse(expectMostRecentItem().isAddSheetVisible)
        }
        viewModel.effects.test {
            assertEquals(LibraryUiEffect.LaunchPhotoPicker, awaitItem())
        }
    }

    @Test
    fun `given the photo picker, when a photo is picked, then the document details open with its uri`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoPicked("content://media/picker/0/42"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42", null), awaitItem())
        }
    }

    @Test
    fun `given the photo picker, when it is closed without a photo, then nothing happens`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoPicked(null))

            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `given the add sheet, when choosing import from files, then the sheet closes and the file picker launches`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnAddClick)
            assertTrue(expectMostRecentItem().isAddSheetVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnImportFromFilesClick)

            // Then
            assertFalse(expectMostRecentItem().isAddSheetVisible)
        }
        viewModel.effects.test {
            assertEquals(LibraryUiEffect.LaunchFilePicker, awaitItem())
        }
    }

    @Test
    fun `given the file picker, when it is closed without a file, then nothing is inspected or opened`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnFilePicked(null))

            // Then
            expectNoEvents()
        }
        assertTrue(documents.inspectCalls.isEmpty())
    }

    @Test
    fun `given a readable PDF, when it is picked, then the document details open with its file name`() = runTest {
        // Given
        documents.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, "Contrato alquiler.pdf"))
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnFilePicked("content://downloads/7"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://downloads/7", "Contrato alquiler"), awaitItem())
        }
    }

    @Test
    fun `given a protected or damaged PDF, when it is picked, then the PDF error shows and nothing opens`() = runTest {
        // Given
        documents.inspectResult = Result.Failure(InspectSourceError.UnreadablePdf)
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnFilePicked("content://downloads/8"))

            // Then
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(R.string.import_error_pdf)), awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `given a file that can't be read, when it is picked, then the unreadable file error shows`() = runTest {
        // Given
        documents.inspectResult = Result.Failure(InspectSourceError.Storage(DataError.Local.PERMISSION_DENIED))
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnFilePicked("content://downloads/9"))

            // Then
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(R.string.import_error_unreadable_file)), awaitItem())
        }
    }

    @Test
    fun `given an image and a PDF, when they load, then only the image card opens the viewer until HU-19`() = runTest {
        // Given
        val viewModel = viewModel()
        val pdf = document("p", "Contrato", categoryId = 2, createdAtMillis = 1_000).copy(type = DocumentType.PDF)

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(listOf(document("i", "DNI", categoryId = 1, createdAtMillis = 2_000), pdf))

            // Then
            assertEquals(listOf(true, false), awaitItem().documents.map { it.isViewable })
        }
    }

    private val dni = document("a", "DNI", categoryId = 1, createdAtMillis = 2_000)
    private val payslip = document("b", "Nómina", categoryId = 2, createdAtMillis = 1_000)

    @Test
    fun `given a document card, when opening its menu and dismissing it, then the menu shows for that card and then closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnDocumentMenuClick("a"))
            val opened = awaitItem()
            viewModel.onAction(LibraryUiAction.OnDocumentMenuDismiss)
            val closed = awaitItem()

            // Then
            assertEquals("a", opened.menuDocumentId)
            assertEquals(null, closed.menuDocumentId)
        }
    }

    @Test
    fun `given the menu of a document, when choosing delete, then the menu closes and the confirmation shows its name`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDocumentMenuClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))

            // Then
            val state = awaitItem()
            assertEquals(null, state.menuDocumentId)
            assertEquals(PendingDeletionUi("a", "DNI"), state.pendingDeletion)
            assertTrue(documents.deleteCalls.isEmpty())
        }
    }

    @Test
    fun `given the confirmation, when cancelling, then it closes and nothing is deleted`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnDeleteCancel)

            // Then
            val state = awaitItem()
            assertEquals(null, state.pendingDeletion)
            assertEquals(listOf("a", "b"), state.documents.map { it.id })
            assertTrue(documents.deleteCalls.isEmpty())
        }
    }

    @Test
    fun `given the confirmation, when confirming, then that document is deleted and the confirmation closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnDeleteConfirm)
            documents.documents.emit(listOf(payslip))

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf(DocumentId("a")), documents.deleteCalls)
            assertEquals(null, state.pendingDeletion)
            assertFalse(state.isDeleting)
            assertEquals(listOf("b"), state.documents.map { it.id })
        }
    }

    @Test
    fun `given deleting fails, when confirming, then the confirmation closes, the error shows and the document stays`() = runTest {
        // Given
        documents.deleteResult = Result.Failure(DataError.Local.PERMISSION_DENIED)
        val viewModel = viewModel()
        viewModel.effects.test {
            viewModel.uiState.test {
                skipItems(1)
                documents.documents.emit(listOf(dni, payslip))
                skipItems(1)
                viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))
                skipItems(1)

                // When
                viewModel.onAction(LibraryUiAction.OnDeleteConfirm)

                // Then
                val state = expectMostRecentItem()
                assertEquals(null, state.pendingDeletion)
                assertFalse(state.isDeleting)
                assertEquals(listOf("a", "b"), state.documents.map { it.id })
            }
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(R.string.delete_document_error)), awaitItem())
        }
    }

    @Test
    fun `given a deletion in progress, when confirming again, then the document is deleted only once`() = runTest {
        // Given
        documents.deleteGate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnDeleteConfirm)
            val deleting = awaitItem()
            viewModel.onAction(LibraryUiAction.OnDeleteConfirm)
            documents.deleteGate?.complete(Unit)

            // Then
            assertTrue(deleting.isDeleting)
            assertEquals(listOf(DocumentId("a")), documents.deleteCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given the confirmation is open, when its document disappears from the library, then the confirmation closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDeleteDocumentClick("a"))
            skipItems(1)

            // When
            documents.documents.emit(listOf(payslip))

            // Then
            assertEquals(null, awaitItem().pendingDeletion)
        }
    }
}
