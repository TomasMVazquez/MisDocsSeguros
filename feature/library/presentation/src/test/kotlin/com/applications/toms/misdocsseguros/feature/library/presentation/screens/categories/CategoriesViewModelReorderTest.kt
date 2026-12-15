package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.MoveCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class CategoriesViewModelReorderTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCategoryRepository()
    private val documents = FakeDocumentRepository().also { it.documents.tryEmit(emptyList()) }

    private fun viewModel() = CategoriesViewModel(
        ObserveCategoriesUseCase(repository),
        ObserveDocumentsUseCase(documents),
        CreateCategoryUseCase(repository),
        UpdateCategoryUseCase(repository),
        DeleteCategoryUseCase(repository, documents),
        MoveCategoryUseCase(repository),
    )

    private fun storedIds(): List<Long> = repository.categories.value.map { it.id.value }

    @Test
    fun `given five categories, when the screen opens, then only the first lacks move up and only the last lacks move down`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val rows = expectMostRecentItem().categories

            // Then
            assertEquals(listOf(false, true, true, true, true), rows.map { it.moveUpAvailable })
            assertEquals(listOf(true, true, true, true, false), rows.map { it.moveDownAvailable })
        }
    }

    @Test
    fun `given five categories, when the screen opens, then each row knows its place and the total`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val rows = expectMostRecentItem().categories

            // Then
            assertEquals(listOf(1, 2, 3, 4, 5), rows.map { it.position })
            assertEquals(listOf(5, 5, 5, 5, 5), rows.map { it.count })
        }
    }

    @Test
    fun `given a category moved to the top, when the list shows it, then the places follow the new order`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            val rows = expectMostRecentItem().categories
            assertEquals(listOf(5L, 1L, 2L, 3L, 4L), rows.map { it.id })
            assertEquals(listOf(1, 2, 3, 4, 5), rows.map { it.position })
        }
    }

    @Test
    fun `given several categories, when the screen opens, then reordering is available`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertTrue(state.canReorder)
        }
    }

    @Test
    fun `given only one category, when the screen opens, then reordering is not available and it has no move actions`() = runTest {
        // Given
        repository.categories.value = repository.categories.value.take(1)
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertFalse(state.canReorder)
            assertFalse(state.categories.single().moveUpAvailable)
            assertFalse(state.categories.single().moveDownAvailable)
        }
    }

    @Test
    fun `given the list, when moving a category, then the repository stores the new order and the list shows it`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 4, toIndex = 1))

            // Then
            assertEquals(listOf(1L, 4L, 2L, 3L, 5L), expectMostRecentItem().categories.map { it.id })
            assertEquals(listOf(listOf(1L, 4L, 2L, 3L, 5L)), repository.reorderCalls.map { calls -> calls.map { it.value } })
            assertEquals(listOf(1L, 4L, 2L, 3L, 5L), storedIds())
        }
    }

    @Test
    fun `given a save in progress, when a category is moved, then the list already shows the new order`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>()
        repository.reorderGate = gate
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            assertEquals(listOf(5L, 1L, 2L, 3L, 4L), expectMostRecentItem().categories.map { it.id })
            assertEquals(listOf(1L, 2L, 3L, 4L, 5L), storedIds())
            gate.complete(Unit)
        }
    }

    @Test
    fun `given a category moved to the top, when the list shows it, then its move flags follow the new positions`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            val rows = expectMostRecentItem().categories
            assertFalse(rows.first().moveUpAvailable)
            assertTrue(rows.first().moveDownAvailable)
            assertFalse(rows.last().moveDownAvailable)
        }
    }

    @Test
    fun `given the storage fails, when a category is moved, then the list goes back to the old order and an error is sent`() = runTest {
        // Given
        repository.reorderFailure = DataError.Local.UNKNOWN
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_reorder_error)), awaitItem())
        }
        viewModel.uiState.test {
            assertEquals(listOf(1L, 2L, 3L, 4L, 5L), expectMostRecentItem().categories.map { it.id })
        }
    }

    @Test
    fun `given the stored categories differ from the shown ones, when moving one, then the list shows the real order and an error is sent`() = runTest {
        // Given
        repository.reorderFailure = DataError.Local.NOT_FOUND
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_reorder_error)), awaitItem())
        }
        viewModel.uiState.test {
            assertEquals(listOf(1L, 2L, 3L, 4L, 5L), expectMostRecentItem().categories.map { it.id })
        }
    }

    @Test
    fun `given a category that is no longer listed, when moving it, then nothing is stored and no error is sent`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 99, toIndex = 0))

            // Then
            expectNoEvents()
        }
        assertTrue(repository.reorderCalls.isEmpty())
    }

    @Test
    fun `given a save in progress, when another category is moved, then both moves show at once and are stored one after the other`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>()
        repository.reorderGate = gate
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 3, toIndex = 1))

            // Then
            assertEquals(listOf(5L, 3L, 1L, 2L, 4L), expectMostRecentItem().categories.map { it.id })
            assertEquals(1, repository.reorderCalls.size)
            gate.complete(Unit)
            cancelAndIgnoreRemainingEvents()
            assertEquals(listOf(5L, 3L, 1L, 2L, 4L), storedIds())
            assertEquals(2, repository.reorderCalls.size)
        }
    }

    @Test
    fun `given a category already in that position, when moving it there, then nothing is stored`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 2, toIndex = 1))

            // Then
            assertTrue(repository.reorderCalls.isEmpty())
            expectNoEvents()
        }
    }

    @Test
    fun `given the menu and the create dialog are open, when a category is moved, then they stay open`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(2))
        viewModel.uiState.test {
            assertEquals(2L, expectMostRecentItem().menuCategoryId)

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 5, toIndex = 0))

            // Then
            assertEquals(2L, expectMostRecentItem().menuCategoryId)
        }
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.uiState.test {
            assertNotNull(expectMostRecentItem().dialog)

            viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 4, toIndex = 0))

            assertNotNull(expectMostRecentItem().dialog)
        }
    }

    @Test
    fun `given an own category, when moving it above a predefined one, then the order is stored regardless of the category kind`() = runTest {
        // Given
        repository.categories.value = repository.categories.value + Category.Custom(CategoryId(6), "Hogar", CategoryIcon.HOME)
        val viewModel = viewModel()

        // When
        viewModel.onAction(CategoriesUiAction.OnCategoryMoved(id = 6, toIndex = 0))

        // Then
        assertEquals(listOf(6L, 1L, 2L, 3L, 4L, 5L), storedIds())
        assertEquals(PredefinedCategory.IDENTITY, (repository.categories.value[1] as Category.Predefined).type)
    }
}
