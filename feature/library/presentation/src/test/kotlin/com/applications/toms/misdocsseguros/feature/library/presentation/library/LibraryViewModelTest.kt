package com.applications.toms.misdocsseguros.feature.library.presentation.library

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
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
        ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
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
        viewModel.onAction(LibraryUiAction.OnAddClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnImportFromGalleryClick)

            // Then
            assertEquals(LibraryUiEffect.LaunchPhotoPicker, awaitItem())
        }
        assertFalse(viewModel.uiState.value.isAddSheetVisible)
    }

    @Test
    fun `given the photo picker, when a photo is picked, then the document details open with its uri`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(LibraryUiAction.OnPhotoPicked("content://media/picker/0/42"))

            // Then
            assertEquals(LibraryUiEffect.NavigateToDocumentDetails("content://media/picker/0/42"), awaitItem())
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
}
