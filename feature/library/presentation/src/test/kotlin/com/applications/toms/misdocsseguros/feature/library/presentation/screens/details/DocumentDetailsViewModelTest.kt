package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class DocumentDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val uri = "content://media/picker/0/42"
    private val documents = FakeDocumentRepository()
    private val categories = FakeCategoryRepository()
    private val captureStore = FakeCameraCaptureStore()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = DocumentDetailsViewModel(
        sourceUri = uri,
        savedStateHandle = savedStateHandle,
        observeCategories = ObserveCategoriesUseCase(categories),
        importDocument = ImportDocumentUseCase(documents),
        discardCameraCapture = DiscardCameraCaptureUseCase(captureStore),
    )

    @Test
    fun `given a picked photo, when the screen opens, then the categories are listed with Other selected`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            // Then
            assertEquals(uri, state.sourceUri)
            assertEquals(
                listOf(CoreUiR.string.category_identity, CoreUiR.string.category_work, CoreUiR.string.category_vehicle, CoreUiR.string.category_health, CoreUiR.string.category_other),
                state.categories.map { (it.label as UiText.StringResource).id },
            )
            assertEquals(5L, state.selectedCategoryId)
        }
    }

    @Test
    fun `given Otros was deleted, when the screen opens, then the first category is selected`() = runTest {
        // Given
        categories.categories.value = categories.categories.value.filterNot { it.id == CategoryId(5) }
        val viewModel = viewModel()

        // When
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            // Then
            assertEquals(1L, state.selectedCategoryId)
        }
    }

    @Test
    fun `given Otros renamed, when the screen opens, then it is still the selected one`() = runTest {
        // Given
        categories.categories.value = categories.categories.value.map {
            if (it.id == CategoryId(5)) (it as Category.Predefined).copy(renamedTo = "Papeles") else it
        }
        val viewModel = viewModel()

        // When
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            // Then
            assertEquals(5L, state.selectedCategoryId)
        }
    }

    @Test
    fun `given an own category, when the screen opens, then it is offered after the predefined ones and can be chosen`() = runTest {
        // Given
        categories.categories.value = categories.categories.value + Category.Custom(CategoryId(6), "Mascotas", CategoryIcon.PETS)
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnCategoryClick(6))

        // When
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            // Then
            assertEquals(UiText.DynamicString("Mascotas"), state.categories.last().label)
            assertEquals(6L, state.selectedCategoryId)
        }
    }

    @Test
    fun `given the suggested name, when it arrives, then it fills the name only once`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested("Documento 8 dic 2026"))
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))
        viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested("Documento 9 dic 2026"))

        // Then
        viewModel.uiState.test { assertEquals("DNI", expectMostRecentItem().name) }
    }

    @Test
    fun `given the name is cleared, when typing, then the name error shows and saving is disabled`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested("Documento 8 dic 2026"))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("  "))

        // Then
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(UiText.StringResource(CoreUiR.string.document_name_required), state.nameError)
            assertFalse(state.canSave)
        }
    }

    @Test
    fun `given the suggested name, when the name changes to empty, then the name error shows and the clear button hides`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested("Documento 8 dic 2026"))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange(""))

        // Then
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("", state.name)
            assertEquals(UiText.StringResource(CoreUiR.string.document_name_required), state.nameError)
            assertFalse(state.canSave)
            assertFalse(state.canClearName)
        }
    }

    @Test
    fun `given an empty name, when saving anyway, then nothing is imported`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange(""))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // Then
        assertTrue(documents.importCalls.isEmpty())
    }

    @Test
    fun `given a name and a category, when saving, then the photo is imported and the screen closes`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))
        viewModel.onAction(DocumentDetailsUiAction.OnCategoryClick(1))

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
        assertEquals(Triple(ImportSource(uri), "DNI", CategoryId(1)), documents.importCalls.single())
    }

    @Test
    fun `given saving is in progress, when tapping save again, then it is ignored`() = runTest {
        // Given
        documents.importGate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // Then
        viewModel.uiState.test { assertTrue(expectMostRecentItem().isSaving) }
        assertEquals(1, documents.importCalls.size)
        documents.importGate?.complete(Unit)
    }

    @Test
    fun `given the phone is full, when saving, then the no-space error shows and the form is kept`() = runTest {
        // Given
        documents.importResult = Result.Failure(DataError.Local.DISK_FULL)
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.ShowError(UiText.StringResource(CoreUiR.string.import_error_no_space)), awaitItem())
        }
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("DNI", state.name)
            assertFalse(state.isSaving)
        }
    }

    @Test
    fun `given the photo can no longer be read, when saving, then the unreadable error shows`() = runTest {
        // Given
        documents.importResult = Result.Failure(DataError.Local.NOT_FOUND)
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.ShowError(UiText.StringResource(CoreUiR.string.import_error_unreadable)), awaitItem())
        }
    }

    @Test
    fun `given the form, when closing, then the screen closes without importing`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnCloseClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
        assertTrue(documents.importCalls.isEmpty())
    }

    @Test
    fun `given a name and category were chosen, when the process is recreated, then they are restored`() = runTest {
        // Given
        val handle = SavedStateHandle()
        viewModel(handle).apply {
            onAction(DocumentDetailsUiAction.OnNameChange("DNI"))
            onAction(DocumentDetailsUiAction.OnCategoryClick(2))
        }

        // When
        val restored = viewModel(handle)

        // Then
        restored.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("DNI", state.name)
            assertEquals(2L, state.selectedCategoryId)
            assertNull(state.nameError)
        }
    }

    @Test
    fun `given the library was filtered by Health, when the screen opens, then Health is selected`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnCategorySuggested(4))

        // Then
        viewModel.uiState.test {
            assertEquals(4L, expectMostRecentItem().selectedCategoryId)
        }
    }

    @Test
    fun `given the user chose Work before rotating, when the suggestion arrives again, then Work is kept`() = runTest {
        // Given
        val handle = SavedStateHandle()
        viewModel(handle).apply {
            onAction(DocumentDetailsUiAction.OnCategorySuggested(4))
            onAction(DocumentDetailsUiAction.OnCategoryClick(2))
        }
        val restored = viewModel(handle)

        // When
        restored.onAction(DocumentDetailsUiAction.OnCategorySuggested(4))

        // Then
        restored.uiState.test {
            assertEquals(2L, expectMostRecentItem().selectedCategoryId)
        }
    }

    @Test
    fun `given a saved photo, when the import succeeds, then the source file is discarded`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
            assertEquals(listOf(uri), captureStore.discarded)
        }
    }

    @Test
    fun `given the import fails, when saving, then the source file is kept for the retry`() = runTest {
        // Given
        documents.importResult = Result.Failure(DataError.Local.DISK_FULL)
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("DNI"))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // Then
        assertTrue(captureStore.discarded.isEmpty())
    }

    @Test
    fun `given the details screen, when closing it, then the source file is discarded`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnCloseClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
            assertEquals(listOf(uri), captureStore.discarded)
        }
    }
}
