package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ConfirmCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SearchDocumentsByNameUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepCameraCapturesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeShareFileStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.PendingDeletionUi
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val documents = FakeDocumentRepository()
    private val categories = FakeCategoryRepository()
    private val captureStore = FakeCameraCaptureStore()
    private val shareStore = FakeShareFileStore()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = LibraryViewModel(
        savedStateHandle,
        ObserveDocumentsUseCase(documents),
        ObserveCategoriesUseCase(categories),
        SearchDocumentsByNameUseCase(),
        InspectImportSourceUseCase(documents),
        ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
        DeleteDocumentUseCase(documents),
        PrepareCameraCaptureUseCase(captureStore),
        ConfirmCameraCaptureUseCase(captureStore),
        DiscardCameraCaptureUseCase(captureStore),
        SweepCameraCapturesUseCase(captureStore),
        PrepareShareUseCase(documents, shareStore),
        SweepShareFilesUseCase(shareStore),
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
            assertEquals(UiText.StringResource(CoreUiR.string.category_identity), cards[0].categoryLabel)
            assertEquals(UiText.StringResource(CoreUiR.string.category_work), cards[1].categoryLabel)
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
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42", null, null), awaitItem())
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
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://downloads/7", "Contrato alquiler", null), awaitItem())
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
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.import_error_pdf)), awaitItem())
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
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.import_error_unreadable_file)), awaitItem())
        }
    }

    @Test
    fun `given a PDF card, when it is tapped, then the viewer opens for that document`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(document("p", "Contrato", categoryId = 2, createdAtMillis = 1_000).copy(type = DocumentType.PDF)))

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnDocumentClick("p"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentViewer("p"), awaitItem())
        }
    }

    // HU-12 · Filtrar la biblioteca por categoría

    private val threeCategories = listOf(
        document("d1", "DNI", categoryId = 1, createdAtMillis = 5_000),
        document("d2", "Nómina noviembre", categoryId = 2, createdAtMillis = 4_000),
        document("d3", "Carnet de conducir", categoryId = 3, createdAtMillis = 3_000),
        document("d4", "Nómina octubre", categoryId = 2, createdAtMillis = 2_000),
    )

    @Test
    fun `given saved documents, when the library opens, then the chips are All plus every category in order with All selected`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(threeCategories)

            // Then
            val filters = awaitItem().filters
            assertEquals(
                listOf(
                    CoreUiR.string.library_filter_all,
                    CoreUiR.string.category_identity,
                    CoreUiR.string.category_work,
                    CoreUiR.string.category_vehicle,
                    CoreUiR.string.category_health,
                    CoreUiR.string.category_other,
                ),
                filters.map { (it.label as UiText.StringResource).id },
            )
            assertEquals(listOf(null, 1L, 2L, 3L, 4L, 5L), filters.map { it.categoryId })
            assertEquals(listOf(true, false, false, false, false, false), filters.map { it.isSelected })
        }
    }

    @Test
    fun `given no documents, when they load, then no chips are shown`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1)

            // When
            documents.documents.emit(emptyList())

            // Then
            val state = awaitItem()
            assertTrue(state.filters.isEmpty())
            assertNull(state.emptyCategoryLabel)
        }
    }

    @Test
    fun `given documents in several categories, when tapping the Work chip, then only Work documents show in the same order and Work is selected`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)

        viewModel.uiState.test {
            assertEquals(4, expectMostRecentItem().documents.size)

            // When
            viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf("Nómina noviembre", "Nómina octubre"), state.documents.map { it.name })
            assertEquals(2L, state.filters.single { it.isSelected }.categoryId)
            assertNull(state.emptyCategoryLabel)
        }
    }

    @Test
    fun `given a category filter, when tapping All, then every document shows again`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))

        viewModel.uiState.test {
            assertEquals(2, expectMostRecentItem().documents.size)

            // When
            viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(null))

            // Then
            val state = expectMostRecentItem()
            assertEquals(4, state.documents.size)
            assertNull(state.filters.single { it.isSelected }.categoryId)
        }
    }

    @Test
    fun `given a category without documents, when choosing it, then the list is empty with that category's empty state`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(4L))

            // Then
            val state = expectMostRecentItem()
            assertTrue(state.documents.isEmpty())
            assertEquals(UiText.StringResource(CoreUiR.string.category_health), state.emptyCategoryLabel)
            assertEquals(6, state.filters.size)
        }
    }

    @Test
    fun `given a filter chosen before rotating, when the view model is recreated from its saved state, then the filter is kept`() = runTest {
        // Given
        val savedState = SavedStateHandle()
        documents.documents.emit(threeCategories)
        viewModel(savedState).onAction(LibraryUiAction.OnCategoryFilterClick(2L))

        // When
        val recreated = viewModel(savedState)

        // Then
        recreated.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(2L, state.filters.single { it.isSelected }.categoryId)
            assertEquals(listOf("Nómina noviembre", "Nómina octubre"), state.documents.map { it.name })
        }
    }

    @Test
    fun `given the Health filter, when a photo is picked, then the document details open with Health suggested`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(4L))

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoPicked("content://media/picker/0/42"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42", null, 4L), awaitItem())
        }
    }

    @Test
    fun `given the Work filter, when a readable PDF is picked, then the document details open with Work suggested`() = runTest {
        // Given
        documents.inspectResult = Result.Success(SourceInfo(DocumentType.PDF, "Contrato.pdf"))
        val viewModel = viewModel()
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnFilePicked("content://downloads/7"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://downloads/7", "Contrato", 2L), awaitItem())
        }
    }

    @Test
    fun `given the Work filter, when the last document is deleted, then the filter goes back to All and the next import suggests no category`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.emit(emptyList())

            // Then
            assertTrue(expectMostRecentItem().filters.isEmpty())
            documents.documents.emit(threeCategories)
            assertNull(expectMostRecentItem().filters.single { it.isSelected }.categoryId)
        }
        viewModel.effects.test {
            viewModel.onAction(LibraryUiAction.OnPhotoPicked("content://media/picker/0/42"))
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42", null, null), awaitItem())
        }
    }

    @Test
    fun `given a saved filter for a category that no longer exists, when the library opens, then All is selected with every document`() = runTest {
        // Given
        val savedState = SavedStateHandle().apply { set("categoryId", 99L) }
        documents.documents.emit(threeCategories)

        // When
        val viewModel = viewModel(savedState)

        // Then
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertNull(state.filters.single { it.isSelected }.categoryId)
            assertEquals(4, state.documents.size)
        }
    }

    // HU-15 · Eliminar un documento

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

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf(DocumentId("a")), documents.deleteCalls)
            assertEquals(null, state.pendingDeletion)
            assertFalse(state.isDeleting)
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
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.delete_document_error)), awaitItem())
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

    @Test
    fun `given the menu of a document, when choosing edit, then the menu closes and the edit screen opens for that document`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.effects.test {
            viewModel.uiState.test {
                skipItems(1)
                documents.documents.emit(listOf(dni, payslip))
                skipItems(1)
                viewModel.onAction(LibraryUiAction.OnDocumentMenuClick("a"))
                skipItems(1)

                // When
                viewModel.onAction(LibraryUiAction.OnEditDocumentClick("a"))

                // Then
                assertEquals(null, expectMostRecentItem().menuDocumentId)
            }
            assertEquals(LibraryUiEffect.NavigateToEditDocument("a"), awaitItem())
        }
    }

    // HU-13 · Buscar un documento por nombre

    @Test
    fun `given documents, when the library opens, then the search is closed and can be opened`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.emit(threeCategories)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.searchQuery)
            assertTrue(state.canSearch)
            assertFalse(state.noSearchResults)
        }
    }

    @Test
    fun `given no documents, when they load, then the search icon is not offered`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.emit(emptyList())

            // Then
            assertFalse(expectMostRecentItem().canSearch)
        }
    }

    @Test
    fun `given documents, when opening the search, then it is open without text and every document still shows`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchOpen)

            // Then
            val state = expectMostRecentItem()
            assertEquals("", state.searchQuery)
            assertEquals(4, state.documents.size)
        }
    }

    @Test
    fun `given the search is open, when typing nomina, then only the payslips show without regard to accents`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("nomina"))

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf("Nómina noviembre", "Nómina octubre"), state.documents.map { it.name })
            assertEquals("nomina", state.searchQuery)
            assertFalse(state.noSearchResults)
        }
    }

    @Test
    fun `given the Work filter, when typing nov, then only the Work document that matches shows`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("nov"))

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf("Nómina noviembre"), state.documents.map { it.name })
            assertEquals(2L, state.filters.single { it.isSelected }.categoryId)
        }
    }

    @Test
    fun `given the Work filter, when typing a name from another category, then nothing matches`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("dni"))

            // Then
            val state = expectMostRecentItem()
            assertTrue(state.documents.isEmpty())
            assertTrue(state.noSearchResults)
        }
    }

    @Test
    fun `given the search is open, when the text matches no document, then the no results message is requested`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("pasaporte"))

            // Then
            val state = expectMostRecentItem()
            assertTrue(state.documents.isEmpty())
            assertTrue(state.noSearchResults)
            assertNull(state.emptyCategoryLabel)
        }
    }

    @Test
    fun `given text with no results, when clearing it, then every document shows again with the search still open`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnSearchOpen)
        viewModel.onAction(LibraryUiAction.OnSearchQueryChange("pasaporte"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange(""))

            // Then
            val state = expectMostRecentItem()
            assertEquals("", state.searchQuery)
            assertEquals(4, state.documents.size)
            assertFalse(state.noSearchResults)
        }
    }

    @Test
    fun `given the Work filter and a search, when closing the search, then the whole Work list shows and the filter stays`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.onAction(LibraryUiAction.OnSearchOpen)
        viewModel.onAction(LibraryUiAction.OnSearchQueryChange("nov"))

        viewModel.uiState.test {
            assertEquals(1, expectMostRecentItem().documents.size)

            // When
            viewModel.onAction(LibraryUiAction.OnSearchClose)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.searchQuery)
            assertEquals(listOf("Nómina noviembre", "Nómina octubre"), state.documents.map { it.name })
            assertEquals(2L, state.filters.single { it.isSelected }.categoryId)
        }
    }

    @Test
    fun `given a category without documents and text typed, when searching, then its empty state shows instead of the no results message`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(4L))
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("dni"))

            // Then
            val state = expectMostRecentItem()
            assertEquals(UiText.StringResource(CoreUiR.string.category_health), state.emptyCategoryLabel)
            assertFalse(state.noSearchResults)
        }
    }

    @Test
    fun `given a search before rotating, when the view model is recreated from its saved state, then the search and its text are kept`() = runTest {
        // Given
        val savedState = SavedStateHandle()
        documents.documents.emit(threeCategories)
        val first = viewModel(savedState)
        first.onAction(LibraryUiAction.OnSearchOpen)
        first.onAction(LibraryUiAction.OnSearchQueryChange("nomina"))

        // When
        val recreated = viewModel(savedState)

        // Then
        recreated.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("nomina", state.searchQuery)
            assertEquals(2, state.documents.size)
        }
    }

    @Test
    fun `given an open search, when the last document is deleted, then the search closes and does not come back with the next import`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnSearchOpen)
        viewModel.onAction(LibraryUiAction.OnSearchQueryChange("dni"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.emit(emptyList())

            // Then
            assertNull(expectMostRecentItem().searchQuery)
            documents.documents.emit(threeCategories)
            val state = expectMostRecentItem()
            assertNull(state.searchQuery)
            assertEquals(4, state.documents.size)
        }
    }

    @Test
    fun `given a search with text, when a photo is picked, then the details open with the category filter only`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.onAction(LibraryUiAction.OnSearchOpen)
        viewModel.onAction(LibraryUiAction.OnSearchQueryChange("nov"))

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoPicked("content://media/picker/0/42"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42", null, 2L), awaitItem())
        }
    }

    @Test
    fun `given the search is open, when typing only spaces, then every document shows and no results message does not appear`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(threeCategories)
        viewModel.onAction(LibraryUiAction.OnSearchOpen)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnSearchQueryChange("   "))

            // Then
            val state = expectMostRecentItem()
            assertEquals(4, state.documents.size)
            assertFalse(state.noSearchResults)
        }
    }

    // HU-16 · Categorías propias

    @Test
    fun `given the top bar menu is closed, when tapping the more button and then dismissing, then it opens and closes`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(LibraryUiAction.OnTopMenuClick)
            val open = expectMostRecentItem().isTopMenuVisible
            viewModel.onAction(LibraryUiAction.OnTopMenuDismiss)

            // Then
            assertTrue(open)
            assertFalse(expectMostRecentItem().isTopMenuVisible)
        }
    }

    @Test
    fun `given the top bar menu is open, when choosing categories, then the menu closes and the screen navigates to categories`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())
        viewModel.onAction(LibraryUiAction.OnTopMenuClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnCategoriesClick)

            // Then
            assertEquals(LibraryUiEffect.NavigateToCategories, awaitItem())
        }
        viewModel.uiState.test { assertFalse(expectMostRecentItem().isTopMenuVisible) }
    }

    @Test
    fun `given a library with an image, when it loads, then creating a pdf from images is available`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(dni))

        // Then
        viewModel.uiState.test { assertTrue(expectMostRecentItem().hasImages) }
    }

    @Test
    fun `given a library with only pdfs, when it loads, then creating a pdf from images is not available`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(dni.copy(type = DocumentType.PDF)))

        // Then
        viewModel.uiState.test { assertFalse(expectMostRecentItem().hasImages) }
    }

    @Test
    fun `given the top bar menu is open, when choosing create pdf, then the menu closes and the screen navigates to the image selection`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(dni))
        viewModel.onAction(LibraryUiAction.OnTopMenuClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnCreatePdfClick)

            // Then
            assertEquals(LibraryUiEffect.NavigateToPdfSelection, awaitItem())
        }
        viewModel.uiState.test { assertFalse(expectMostRecentItem().isTopMenuVisible) }
    }

    @Test
    fun `given an own category and saved documents, when the library loads, then its chip is listed after the predefined ones`() = runTest {
        // Given
        categories.categories.value = categories.categories.value + Category.Custom(CategoryId(6), "Mascotas", CategoryIcon.PETS)
        val viewModel = viewModel()
        documents.documents.emit(listOf(dni))

        viewModel.uiState.test {
            // When
            val filters = expectMostRecentItem().filters

            // Then
            assertEquals(UiText.DynamicString("Mascotas"), filters.last().label)
            assertEquals(6L, filters.last().categoryId)
        }
    }

    // HU-17 · Renombrar y eliminar categorías propias

    @Test
    fun `given the filter on an own category, when it is deleted and its documents move to Otros, then All is selected with every document`() = runTest {
        // Given
        val home = Category.Custom(CategoryId(6), "Hogar", CategoryIcon.HOME)
        categories.categories.value = categories.categories.value + home
        val deed = document("a", "Escritura", categoryId = 6, createdAtMillis = 2_000)
        val dni = document("b", "DNI", categoryId = 1, createdAtMillis = 1_000)
        val viewModel = viewModel()
        documents.documents.emit(listOf(deed, dni))

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(6L))
            assertEquals(listOf("Escritura"), expectMostRecentItem().documents.map { it.name })

            // When
            documents.documents.emit(listOf(deed.copy(categoryId = CategoryId(5)), dni))
            categories.categories.value = categories.categories.value.filterNot { it.id == home.id }

            // Then
            val state = expectMostRecentItem()
            assertNull(state.filters.single { it.isSelected }.categoryId)
            assertEquals(listOf("Escritura", "DNI"), state.documents.map { it.name })
        }
    }

    private val photoUri = "content://captures/camera/photo_1.jpg"

    private suspend fun LibraryViewModel.scanAndCapture() {
        effects.test {
            onAction(LibraryUiAction.OnScanClick)
            assertEquals(LibraryUiEffect.RequestCameraPermission, awaitItem())
            onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))
            assertEquals(LibraryUiEffect.LaunchCamera(photoUri), awaitItem())
        }
    }

    private suspend fun LibraryViewModel.takePhotoAndCapture() {
        effects.test {
            onAction(LibraryUiAction.OnTakePhotoClick)
            assertEquals(LibraryUiEffect.RequestCameraPermission, awaitItem())
            onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))
            assertEquals(LibraryUiEffect.LaunchCamera(photoUri), awaitItem())
        }
    }

    private suspend fun LibraryViewModel.grantCameraAndCapture() {
        effects.test {
            onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))
            assertEquals(LibraryUiEffect.LaunchCamera(photoUri), awaitItem())
        }
    }

    @Test
    fun `given the add sheet, when choosing take a photo, then the sheet closes and the camera permission is requested`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnAddClick)
            assertTrue(expectMostRecentItem().isAddSheetVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnTakePhotoClick)

            // Then
            assertFalse(expectMostRecentItem().isAddSheetVisible)
        }
        viewModel.effects.test {
            assertEquals(LibraryUiEffect.RequestCameraPermission, awaitItem())
        }
    }

    @Test
    fun `given the camera permission is granted, when the result arrives, then the camera launches on a fresh capture file`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))

            // Then
            assertEquals(LibraryUiEffect.LaunchCamera(photoUri), awaitItem())
        }
    }

    @Test
    fun `given the capture file can't be created, when the permission is granted, then the camera error is shown and nothing launches`() = runTest {
        // Given
        captureStore.createResult = Result.Failure(DataError.Local.DISK_FULL)
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = true, canAskAgain = true))

            // Then
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)), awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `given the permission is denied but the system can ask again, when the result arrives, then a message explains it and no dialog opens`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {

            // When
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = false, canAskAgain = true))

            // Then
            assertFalse(expectMostRecentItem().isCameraSettingsDialogVisible)
        }
        viewModel.effects.test {
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.camera_permission_denied)), awaitItem())
            assertTrue(captureStore.discarded.isEmpty())
        }
    }

    @Test
    fun `given the permission is denied for good, when the result arrives, then the settings dialog opens`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {

            // When
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = false, canAskAgain = false))

            // Then
            assertTrue(expectMostRecentItem().isCameraSettingsDialogVisible)
        }
        viewModel.effects.test {
            expectNoEvents()
        }
    }

    @Test
    fun `given the settings dialog, when tapping Open settings, then it closes and the app settings open`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = false, canAskAgain = false))
            assertTrue(expectMostRecentItem().isCameraSettingsDialogVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnOpenAppSettingsClick)

            // Then
            assertFalse(expectMostRecentItem().isCameraSettingsDialogVisible)
        }
        viewModel.effects.test {
            assertEquals(LibraryUiEffect.OpenAppSettings, awaitItem())
        }
    }

    @Test
    fun `given the settings dialog, when cancelling it, then it closes and nothing else happens`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(emptyList())

        viewModel.uiState.test {
            viewModel.onAction(LibraryUiAction.OnCameraPermissionResult(granted = false, canAskAgain = false))
            assertTrue(expectMostRecentItem().isCameraSettingsDialogVisible)

            // When
            viewModel.onAction(LibraryUiAction.OnCameraSettingsDialogDismiss)

            // Then
            assertFalse(expectMostRecentItem().isCameraSettingsDialogVisible)
        }
        viewModel.effects.test {
            expectNoEvents()
        }
    }

    @Test
    fun `given a photo was taken, when the camera confirms it, then the crop opens with the photo and the suggested name`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.grantCameraAndCapture()
        captureStore.urisWithContent += photoUri

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto 13 dic 2026", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToCrop(photoUri, "Foto 13 dic 2026", null), awaitItem())
            assertTrue(captureStore.discarded.isEmpty())
        }
    }

    @Test
    fun `given the Work filter, when a photo is confirmed, then Work travels to the crop`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(document("a", "DNI", categoryId = 1, createdAtMillis = 1)))
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.grantCameraAndCapture()
        captureStore.urisWithContent += photoUri

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToCrop(photoUri, "Foto", 2L), awaitItem())
        }
    }

    @Test
    fun `given the camera was cancelled, when the result arrives, then nothing opens and the capture file is discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.grantCameraAndCapture()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = false, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            expectNoEvents()
            assertEquals(listOf(photoUri), captureStore.discarded)
        }
    }

    @Test
    fun `given a camera that reports success without writing the photo, when the result arrives, then it counts as cancelled`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.grantCameraAndCapture()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            expectNoEvents()
            assertEquals(listOf(photoUri), captureStore.discarded)
        }
    }

    @Test
    fun `given no camera app answers, when the launch fails, then the camera error is shown and the capture file is discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.grantCameraAndCapture()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnCameraLaunchFailed)

            // Then
            assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)), awaitItem())
            assertEquals(listOf(photoUri), captureStore.discarded)
        }
    }

    @Test
    fun `given the process died with the camera open, when the screen is rebuilt, then the photo still opens the crop`() = runTest {
        // Given
        val savedState = SavedStateHandle()
        viewModel(savedState).grantCameraAndCapture()
        captureStore.urisWithContent += photoUri
        val rebuilt = viewModel(savedState)

        rebuilt.effects.test {
            // When
            rebuilt.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToCrop(photoUri, "Foto", null), awaitItem())
        }
    }

    @Test
    fun `given the add sheet, when choosing scan, then the sheet closes and the camera permission is requested`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(LibraryUiAction.OnAddClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnScanClick)

            // Then
            assertEquals(LibraryUiEffect.RequestCameraPermission, awaitItem())
        }
        assertFalse(viewModel.uiState.value.isAddSheetVisible)
    }

    @Test
    fun `given a scan was started, when the camera confirms the photo, then the scan opens with the photo and the scan name`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.scanAndCapture()
        captureStore.urisWithContent += photoUri

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo 14 dic 2026"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToScan(photoUri, "Escaneo 14 dic 2026", null), awaitItem())
        }
    }

    @Test
    fun `given the Work filter, when a scan photo is confirmed, then Work travels to the scan`() = runTest {
        // Given
        val viewModel = viewModel()
        documents.documents.emit(listOf(document("a", "DNI", categoryId = 1, createdAtMillis = 1)))
        viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2L))
        viewModel.scanAndCapture()
        captureStore.urisWithContent += photoUri

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToScan(photoUri, "Escaneo", 2L), awaitItem())
        }
    }

    @Test
    fun `given a scan was done before, when taking a plain photo afterwards, then it goes to the crop again`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.scanAndCapture()
        captureStore.urisWithContent += photoUri
        viewModel.effects.test {
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))
            assertEquals(LibraryUiEffect.NavigateToScan(photoUri, "Escaneo", null), awaitItem())
        }
        viewModel.takePhotoAndCapture()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToCrop(photoUri, "Foto", null), awaitItem())
        }
    }

    @Test
    fun `given the scan camera was cancelled, when the result arrives, then nothing opens and the capture file is discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.scanAndCapture()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = false, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            expectNoEvents()
            assertEquals(listOf(photoUri), captureStore.discarded)
        }
    }

    @Test
    fun `given the process died with the scan camera open, when the screen is rebuilt, then the photo still opens the scan`() = runTest {
        // Given
        val savedState = SavedStateHandle()
        val original = viewModel(savedState)
        original.scanAndCapture()
        captureStore.urisWithContent += photoUri
        val rebuilt = viewModel(savedState)

        rebuilt.effects.test {
            // When
            rebuilt.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToScan(photoUri, "Escaneo", null), awaitItem())
        }
    }

    @Test
    fun `given a photo result with no capture in progress, when it arrives, then nothing opens`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoTaken(success = true, suggestedName = "Foto", suggestedScanName = "Escaneo"))

            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `given a new screen, when the library opens, then leftovers of earlier captures are swept`() = runTest {
        // When
        viewModel()

        // Then
        assertEquals(listOf<String?>(null), captureStore.sweptKeeping)
    }

    @Test
    fun `given a capture in progress, when the screen is rebuilt, then the sweep keeps that capture`() = runTest {
        // Given
        val savedState = SavedStateHandle()
        viewModel(savedState).grantCameraAndCapture()

        // When
        viewModel(savedState)

        // Then
        assertEquals(listOf<String?>(null, photoUri), captureStore.sweptKeeping)
    }

    // HU-35 · Compartir varios desde el menú de la biblioteca

    @Test
    fun `given the top menu is open, when choosing share several, then selection mode opens with nothing marked and the menu closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnTopMenuClick)
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnShareManyClick)

            // Then
            val state = expectMostRecentItem()
            assertEquals(emptySet<String>(), state.selection)
            assertFalse(state.isTopMenuVisible)
        }
    }

    @Test
    fun `given selection mode opened from the menu, when it shows, then no card is marked`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnShareManyClick)

            // Then
            assertEquals(listOf(false, false), expectMostRecentItem().documents.map { it.isSelected })
        }
    }

    @Test
    fun `given a card menu, when choosing share, then only that document is shared without entering selection mode`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDocumentMenuClick("a"))
            skipItems(1)

            viewModel.effects.test {
                // When
                viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
                viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

                // Then
                assertEquals(
                    LibraryUiEffect.LaunchShare(listOf(ShareFile("content://share/DNI.jpg", "DNI.jpg", "image/jpeg"))),
                    awaitItem(),
                )
            }
            val state = expectMostRecentItem()
            assertNull(state.selection)
            assertNull(state.menuDocumentId)
            assertFalse(state.isPreparingShare)
        }
    }

    @Test
    fun `given a card menu, when sharing that document fails, then the error shows and selection mode stays closed`() = runTest {
        // Given
        val viewModel = viewModel()
        shareStore.failure = DataError.Local.DISK_FULL
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)

            viewModel.effects.test {
                // When
                viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
                viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

                // Then
                assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_share_error)), awaitItem())
            }
            val state = expectMostRecentItem()
            assertNull(state.selection)
            assertFalse(state.isPreparingShare)
        }
    }

    @Test
    fun `given copies being prepared for one document, when choosing share again, then it only prepares once`() = runTest {
        // Given
        val viewModel = viewModel()
        shareStore.gate = CompletableDeferred()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)
            viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

            // Then
            assertTrue(expectMostRecentItem().isPreparingShare)
            shareStore.gate!!.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(1, shareStore.prepared.size)
    }

    @Test
    fun `given a card menu, when choosing share, then the options sheet opens for that document and nothing is prepared yet`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnDocumentMenuClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))

            // Then
            val state = expectMostRecentItem()
            assertEquals(setOf("a"), state.pendingShareIds)
            assertNull(state.menuDocumentId)
            assertNull(state.selection)
        }
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given two marked documents, when pressing share, then the options sheet opens for both and nothing is prepared yet`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))

            // When
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)

            // Then
            assertEquals(setOf("a", "b"), expectMostRecentItem().pendingShareIds)
        }
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given the options sheet, when choosing with watermark, then it goes to the watermark screen with those documents and the sheet closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
            skipItems(1)

            viewModel.effects.test {
                // When
                viewModel.onAction(LibraryUiAction.OnShareWithWatermarkClick)

                // Then
                assertEquals(LibraryUiEffect.NavigateToWatermark(listOf("a")), awaitItem())
            }
            assertNull(expectMostRecentItem().pendingShareIds)
        }
        assertTrue(shareStore.prepared.isEmpty())
        assertTrue(shareStore.watermarked.isEmpty())
    }

    @Test
    fun `given the options sheet, when dismissing it, then it closes without sharing`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareDocumentClick("a"))
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnShareOptionsDismiss)

            // Then
            assertNull(expectMostRecentItem().pendingShareIds)
        }
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given selection mode, when tapping cards, then they are marked and unmarked without opening the viewer`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)

            // When
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))

            // Then
            assertEquals(setOf("a", "b"), expectMostRecentItem().selection)

            // When
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))

            // Then
            assertEquals(setOf("b"), expectMostRecentItem().selection)
        }
        viewModel.effects.test { expectNoEvents() }
    }

    @Test
    fun `given selection mode, when closing it, then nothing is shared and the selection is gone`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)

            // When
            viewModel.onAction(LibraryUiAction.OnSelectionClose)

            // Then
            assertNull(expectMostRecentItem().selection)
        }
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given two documents marked, when sharing, then one share launches with both copies and selection mode closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))
            skipItems(3)

            viewModel.effects.test {
                // When
                viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
                viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

                // Then
                assertEquals(
                    LibraryUiEffect.LaunchShare(
                        listOf(
                            ShareFile("content://share/DNI.jpg", "DNI.jpg", "image/jpeg"),
                            ShareFile("content://share/Nómina.jpg", "Nómina.jpg", "image/jpeg"),
                        ),
                    ),
                    awaitItem(),
                )
            }
            val state = expectMostRecentItem()
            assertNull(state.selection)
            assertFalse(state.isPreparingShare)
        }
    }

    @Test
    fun `given a copy that fails, when sharing, then the error shows and the selection stays`() = runTest {
        // Given
        val viewModel = viewModel()
        shareStore.failure = DataError.Local.DISK_FULL
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)

            viewModel.effects.test {
                // When
                viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
                viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

                // Then
                assertEquals(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_share_error)), awaitItem())
            }
            val state = expectMostRecentItem()
            assertEquals(setOf("a"), state.selection)
            assertFalse(state.isPreparingShare)
        }
    }

    @Test
    fun `given everything unmarked, when pressing share, then nothing is prepared`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(3)

            // When
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

            // Then
            expectNoEvents()
        }
        assertTrue(shareStore.prepared.isEmpty())
    }

    @Test
    fun `given copies being prepared, when pressing share again, then it only prepares once and shows progress`() = runTest {
        // Given
        val viewModel = viewModel()
        shareStore.gate = CompletableDeferred()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)

            // When
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)

            // Then
            assertTrue(expectMostRecentItem().isPreparingShare)
            shareStore.gate!!.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(1, shareStore.prepared.size)
    }

    @Test
    fun `given a marked document that is deleted elsewhere, when the list updates, then it leaves the selection`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))
            skipItems(3)

            // When
            documents.documents.emit(listOf(payslip))

            // Then
            assertEquals(setOf("b"), expectMostRecentItem().selection)
        }
    }

    @Test
    fun `given a marked document, when the category filter hides it, then it stays marked`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)

            // When
            viewModel.onAction(LibraryUiAction.OnCategoryFilterClick(2))

            // Then
            val state = expectMostRecentItem()
            assertEquals(listOf("b"), state.documents.map { it.id })
            assertEquals(setOf("a"), state.selection)
        }
    }

    @Test
    fun `given a new screen, when the library opens, then leftovers of earlier shares are swept`() = runTest {
        // When
        viewModel()

        // Then
        assertEquals(1, shareStore.clearCalls)
    }

    @Test
    fun `given a share was launched, when the screen resumes, then the shared copies are swept once`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)
            cancelAndIgnoreRemainingEvents()
        }

        // When
        viewModel.onAction(LibraryUiAction.OnShareLaunched)
        viewModel.onAction(LibraryUiAction.OnScreenResumed)
        viewModel.onAction(LibraryUiAction.OnScreenResumed)

        // Then
        assertEquals(2, shareStore.clearCalls)
    }

    @Test
    fun `given no share was launched, when the screen resumes, then nothing is swept`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(LibraryUiAction.OnScreenResumed)

        // Then
        assertEquals(1, shareStore.clearCalls)
    }

    @Test
    fun `given selection mode, when the list shows, then each card says whether it is marked and outside the mode they say nothing`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni, payslip))
            assertEquals(listOf(null, null), awaitItem().documents.map { it.isSelected })

            // When
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("b"))

            // Then
            assertEquals(listOf(false, true), expectMostRecentItem().documents.map { it.isSelected })
        }
    }

    @Test
    fun `given the share sheet not opened yet, when the screen resumes, then the copies are kept`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)
            cancelAndIgnoreRemainingEvents()
        }

        // When
        viewModel.onAction(LibraryUiAction.OnScreenResumed)

        // Then
        assertEquals(1, shareStore.clearCalls)
    }

    @Test
    fun `given copies being prepared, when closing the selection, then the selection stays and it keeps preparing`() = runTest {
        // Given
        val viewModel = viewModel()
        shareStore.gate = CompletableDeferred()
        viewModel.uiState.test {
            skipItems(1)
            documents.documents.emit(listOf(dni))
            skipItems(1)
            viewModel.onAction(LibraryUiAction.OnShareManyClick)
            viewModel.onAction(LibraryUiAction.OnDocumentClick("a"))
            skipItems(2)
            viewModel.onAction(LibraryUiAction.OnShareSelectedClick)
            viewModel.onAction(LibraryUiAction.OnShareAsIsClick)
            skipItems(1)

            // When
            viewModel.onAction(LibraryUiAction.OnSelectionClose)

            // Then
            val state = viewModel.uiState.value
            assertNotNull(state.selection)
            assertTrue(state.isPreparingShare)
            shareStore.gate!!.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(0, shareStore.clearCalls)
    }
}
