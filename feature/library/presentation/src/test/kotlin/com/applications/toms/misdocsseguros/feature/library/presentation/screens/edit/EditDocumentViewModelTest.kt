package com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class EditDocumentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val documents = FakeDocumentRepository()
    private val dni = document("a", "DNI", categoryId = 1, createdAtMillis = 0)

    private fun viewModel(
        documentId: String = "a",
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ) = EditDocumentViewModel(
        documentId = documentId,
        savedStateHandle = savedStateHandle,
        observeDocuments = ObserveDocumentsUseCase(documents),
        observeCategories = ObserveCategoriesUseCase(FakeCategoryRepository()),
        resolveDocumentPath = ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
        updateDocument = UpdateDocumentUseCase(documents),
    )

    @Test
    fun `given a saved document, when the screen opens, then its current name and category show with the editing title`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()

        // When
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            // Then
            assertEquals("DNI", state.name)
            assertEquals(1L, state.selectedCategoryId)
            assertEquals("file:///data/files/documents/a.jpg", state.sourceUri)
            assertTrue(state.isEditing)
            assertEquals(5, state.categories.size)
        }
    }

    @Test
    fun `given the document no longer exists, when the screen opens, then it goes back`() = runTest {
        // Given
        documents.documents.emit(emptyList())
        val viewModel = viewModel()

        // When
        viewModel.effects.test {
            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given a new name and category, when saving, then the document is updated with them and the screen goes back`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()
        viewModel.effects.test {
            viewModel.onAction(DocumentDetailsUiAction.OnNameChange("Pasaporte"))
            viewModel.onAction(DocumentDetailsUiAction.OnCategoryClick(2))

            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(listOf(Triple(DocumentId("a"), "Pasaporte", CategoryId(2))), documents.updateCalls)
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given nothing changed, when saving, then the document is saved as it is and the screen goes back`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()
        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(listOf(Triple(DocumentId("a"), "DNI", CategoryId(1))), documents.updateCalls)
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given the name is cleared, when saving, then the name error shows and nothing is saved`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange(""))

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // Then
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(UiText.StringResource(CoreUiR.string.document_name_required), state.nameError)
            assertFalse(state.canSave)
            assertTrue(documents.updateCalls.isEmpty())
        }
    }

    @Test
    fun `given a name, when the name changes to empty, then the name error shows and the clear button hides`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()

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
    fun `given saving fails, when saving, then the error shows and what was typed stays`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        documents.updateResult = Result.Failure(DataError.Local.DISK_FULL)
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("Pasaporte"))
        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.ShowError(UiText.StringResource(CoreUiR.string.edit_document_error)), awaitItem())
            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertEquals("Pasaporte", state.name)
                assertFalse(state.isSaving)
            }
        }
    }

    @Test
    fun `given a save in progress, when saving again, then the document is updated only once`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        documents.updateGate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // When
        viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

        // Then
        assertEquals(1, documents.updateCalls.size)
        viewModel.uiState.test { assertTrue(expectMostRecentItem().isSaving) }
        documents.updateGate?.complete(Unit)
    }

    @Test
    fun `given edits, when closing, then the screen goes back without saving`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val viewModel = viewModel()
        viewModel.onAction(DocumentDetailsUiAction.OnNameChange("Pasaporte"))
        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnCloseClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
            assertTrue(documents.updateCalls.isEmpty())
        }
    }

    @Test
    fun `given edits and a recreated screen, when it opens again, then the typed name and category come back`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val saved = SavedStateHandle()
        val first = viewModel(savedStateHandle = saved)
        first.onAction(DocumentDetailsUiAction.OnNameChange("Pasaporte"))
        first.onAction(DocumentDetailsUiAction.OnCategoryClick(2))

        // When
        val second = viewModel(savedStateHandle = saved)

        // Then
        second.uiState.test {
            val state = expectMostRecentItem()
            assertEquals("Pasaporte", state.name)
            assertEquals(2L, state.selectedCategoryId)
        }
    }

    @Test
    fun `given the document was deleted while editing, when saving, then the screen goes back instead of offering a retry`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        documents.updateResult = Result.Failure(DataError.Local.NOT_FOUND)
        val viewModel = viewModel()
        viewModel.effects.test {
            // When
            viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)

            // Then
            assertEquals(DocumentDetailsUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given a blank name restored after a rotation, when the screen opens again, then the name error shows`() = runTest {
        // Given
        documents.documents.emit(listOf(dni))
        val saved = SavedStateHandle()
        viewModel(savedStateHandle = saved).onAction(DocumentDetailsUiAction.OnNameChange(""))

        // When
        val restored = viewModel(savedStateHandle = saved)

        // Then
        restored.uiState.test {
            assertEquals(UiText.StringResource(CoreUiR.string.document_name_required), expectMostRecentItem().nameError)
        }
    }
}
