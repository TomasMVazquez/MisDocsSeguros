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
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.PendingCategoryDeletionUi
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

class CategoriesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCategoryRepository()
    private val documents = FakeDocumentRepository().also { it.documents.tryEmit(emptyList()) }
    private val predefinedNames = mapOf(
        PredefinedCategory.IDENTITY to "Identidad",
        PredefinedCategory.WORK to "Trabajo",
        PredefinedCategory.VEHICLE to "Vehículo",
        PredefinedCategory.HEALTH to "Salud",
        PredefinedCategory.OTHER to "Otros",
    )

    private fun CategoriesUiState.ownLabels(): List<UiText> = categories.map { it.label }.filterIsInstance<UiText.DynamicString>()

    private fun viewModel() = CategoriesViewModel(
        ObserveCategoriesUseCase(repository),
        ObserveDocumentsUseCase(documents),
        CreateCategoryUseCase(repository),
        UpdateCategoryUseCase(repository),
        DeleteCategoryUseCase(repository, documents),
        MoveCategoryUseCase(repository),
    ).also { it.onAction(CategoriesUiAction.OnPredefinedNamesResolved(predefinedNames)) }

    @Test
    fun `given only predefined categories, when the screen opens, then it lists them in order and no own ones`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(
                listOf(
                    UiText.StringResource(CoreUiR.string.category_identity),
                    UiText.StringResource(CoreUiR.string.category_work),
                    UiText.StringResource(CoreUiR.string.category_vehicle),
                    UiText.StringResource(CoreUiR.string.category_health),
                    UiText.StringResource(CoreUiR.string.category_other),
                ),
                state.categories.map { it.label },
            )
            assertTrue(state.ownLabels().isEmpty())
            assertNull(state.dialog)
        }
    }

    @Test
    fun `given own categories, when the screen opens, then they are listed after the predefined ones with the name as written`() = runTest {
        // Given
        repository.categories.value = repository.categories.value + Category.Custom(CategoryId(6), "Mascotas", CategoryIcon.PETS)
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(6, state.categories.size)
            assertEquals(listOf(UiText.DynamicString("Mascotas")), state.ownLabels())
        }
    }

    @Test
    fun `given the list, when tapping create, then the dialog opens empty with the first icon selected`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCreateClick)

            // Then
            val dialog = expectMostRecentItem().dialog!!
            assertEquals("", dialog.name)
            assertEquals(CategoryIcon.HOME, dialog.icon)
            assertNull(dialog.error)
        }
    }

    @Test
    fun `given the dialog is open, when dismissing it, then it closes and nothing is created`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDialogDismiss)

            // Then
            assertNull(expectMostRecentItem().dialog)
            assertTrue(repository.createCalls.isEmpty())
        }
    }

    @Test
    fun `given the dialog is open, when typing a name and picking an icon, then the dialog keeps both`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnNameChanged("Mascotas"))
            viewModel.onAction(CategoriesUiAction.OnIconSelected(CategoryIcon.PETS))

            // Then
            val dialog = expectMostRecentItem().dialog!!
            assertEquals("Mascotas", dialog.name)
            assertEquals(CategoryIcon.PETS, dialog.icon)
        }
    }

    @Test
    fun `given a name and an icon in the dialog, when clearing the name, then the name is empty and the icon is kept`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Mascotas"))
        viewModel.onAction(CategoriesUiAction.OnIconSelected(CategoryIcon.PETS))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnNameChanged(""))

            // Then
            val dialog = expectMostRecentItem().dialog!!
            assertEquals("", dialog.name)
            assertEquals(CategoryIcon.PETS, dialog.icon)
            assertFalse(dialog.canClearName)
        }
    }

    @Test
    fun `given a very long name, when typing it, then it is cut at 30 characters`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnNameChanged("a".repeat(45)))

            // Then
            assertEquals(30, expectMostRecentItem().dialog!!.name.length)
        }
    }

    @Test
    fun `given a free name, when confirming, then the category is created, the dialog closes and it is listed`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Hogar"))
        viewModel.onAction(CategoriesUiAction.OnIconSelected(CategoryIcon.KEY))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.dialog)
            assertEquals(listOf(UiText.DynamicString("Hogar")), state.ownLabels())
            assertEquals(listOf("Hogar" to CategoryIcon.KEY), repository.createCalls)
        }
    }

    @Test
    fun `given an empty name, when confirming, then the dialog stays open with the required-name error and nothing is created`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_required), expectMostRecentItem().dialog!!.error)
            assertTrue(repository.createCalls.isEmpty())
        }
    }

    @Test
    fun `given an own category exists, when confirming the same name in other case and accents, then the duplicate error shows`() = runTest {
        // Given
        repository.categories.value = repository.categories.value + Category.Custom(CategoryId(6), "Educación", CategoryIcon.EDUCATION)
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("EDUCACION"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_duplicate), expectMostRecentItem().dialog!!.error)
            assertTrue(repository.createCalls.isEmpty())
        }
    }

    @Test
    fun `given the predefined names in the phone language, when confirming one of them, then the duplicate error shows`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("salúd"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_duplicate), expectMostRecentItem().dialog!!.error)
        }
    }

    @Test
    fun `given an error is showing, when typing again, then the error clears`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnNameChanged("H"))

            // Then
            assertNull(expectMostRecentItem().dialog!!.error)
        }
    }

    @Test
    fun `given the storage fails, when confirming, then an error message is sent and the dialog keeps what was typed`() = runTest {
        // Given
        repository.createFailure = DataError.Local.DISK_FULL
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Hogar"))

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_create_error)), awaitItem())
        }
        viewModel.uiState.test {
            val dialog = expectMostRecentItem().dialog!!
            assertEquals("Hogar", dialog.name)
            assertFalse(dialog.isSaving)
        }
    }

    @Test
    fun `given a creation in progress, when confirming again, then only one category is created`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>()
        repository.createGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Hogar"))
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

        // When
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)
        gate.complete(Unit)

        // Then
        assertEquals(1, repository.createCalls.size)
    }

    @Test
    fun `given a creation in progress, when dismissing the dialog, then it stays open until the creation ends`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>()
        repository.createGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Hogar"))
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

        viewModel.uiState.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnDialogDismiss)

            // Then
            assertNotNull(expectMostRecentItem().dialog)
            gate.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given the screen, when tapping back, then it navigates back`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnBackClick)

            // Then
            assertEquals(CategoriesUiEffect.NavigateBack, awaitItem())
        }
    }

    // HU-17 · Renombrar y eliminar categorías propias

    private val home = Category.Custom(CategoryId(6), "Hogar", CategoryIcon.HOME)
    private val pets = Category.Custom(CategoryId(7), "Mascotas", CategoryIcon.PETS)

    private fun withOwnCategories() {
        repository.categories.value = repository.categories.value + home + pets
    }

    @Test
    fun `given an own category, when opening its menu and dismissing it, then the menu shows for that row and then closes`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(6))
            val open = expectMostRecentItem().menuCategoryId
            viewModel.onAction(CategoriesUiAction.OnCategoryMenuDismiss)

            // Then
            assertEquals(6L, open)
            assertNull(expectMostRecentItem().menuCategoryId)
        }
    }

    @Test
    fun `given the menu of an own category, when choosing rename, then the menu closes and the dialog opens with its name and icon`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnRenameClick(6))

            // Then
            val state = expectMostRecentItem()
            assertNull(state.menuCategoryId)
            val dialog = state.dialog!!
            assertEquals(6L, dialog.editingId)
            assertEquals("Hogar", dialog.name)
            assertEquals(CategoryIcon.HOME, dialog.icon)
        }
    }

    @Test
    fun `given the rename dialog, when typing a free name and confirming, then it is saved, the dialog closes and the row shows it`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Casa"))
        viewModel.onAction(CategoriesUiAction.OnIconSelected(CategoryIcon.KEY))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.dialog)
            assertEquals(listOf(UiText.DynamicString("Casa"), UiText.DynamicString("Mascotas")), state.ownLabels())
            assertEquals(listOf(Triple(CategoryId(6), "Casa", CategoryIcon.KEY)), repository.updateCalls)
            assertTrue(repository.createCalls.isEmpty())
        }
    }

    @Test
    fun `given the rename dialog, when confirming its own name in another case, then it is saved without a duplicate error`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("HOGAR"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertNull(expectMostRecentItem().dialog)
            assertEquals(1, repository.updateCalls.size)
        }
    }

    @Test
    fun `given the rename dialog, when confirming the name of another category, then the duplicate error shows and nothing is saved`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("mascotas"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_duplicate), expectMostRecentItem().dialog!!.error)
            assertTrue(repository.updateCalls.isEmpty())
        }
    }

    @Test
    fun `given the rename dialog, when confirming an empty name, then the required error shows and nothing is saved`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged(""))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_required), expectMostRecentItem().dialog!!.error)
            assertTrue(repository.updateCalls.isEmpty())
        }
    }

    @Test
    fun `given the storage fails, when confirming a rename, then an error message is sent and the dialog keeps what was typed`() = runTest {
        // Given
        withOwnCategories()
        repository.updateFailure = DataError.Local.DISK_FULL
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Casa"))

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_rename_error)), awaitItem())
        }
        viewModel.uiState.test {
            val dialog = expectMostRecentItem().dialog!!
            assertEquals("Casa", dialog.name)
            assertFalse(dialog.isSaving)
        }
    }

    @Test
    fun `given the category is gone, when confirming a rename, then the dialog closes and an error message is sent`() = runTest {
        // Given
        withOwnCategories()
        repository.updateFailure = DataError.Local.NOT_FOUND
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Casa"))

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_rename_error)), awaitItem())
        }
        viewModel.uiState.test { assertNull(expectMostRecentItem().dialog) }
    }

    @Test
    fun `given a rename in progress, when confirming again, then only one update is made`() = runTest {
        // Given
        withOwnCategories()
        val gate = CompletableDeferred<Unit>()
        repository.updateGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Casa"))
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

        // When
        viewModel.onAction(CategoriesUiAction.OnSaveConfirm)
        gate.complete(Unit)

        // Then
        assertEquals(1, repository.updateCalls.size)
    }

    @Test
    fun `given an own category with two documents, when choosing delete, then the menu closes and the warning counts them`() = runTest {
        // Given
        withOwnCategories()
        documents.documents.tryEmit(
            listOf(document("a", "Escritura", 6, 3), document("b", "Seguro", 6, 2), document("c", "DNI", 1, 1)),
        )
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

            // Then
            val state = expectMostRecentItem()
            assertNull(state.menuCategoryId)
            assertEquals(
                PendingCategoryDeletionUi(
                    id = 6,
                    name = UiText.DynamicString("Hogar"),
                    documentCount = 2,
                    destinationName = UiText.StringResource(CoreUiR.string.category_other),
                    recreatesDestination = false,
                ),
                state.pendingDeletion,
            )
        }
    }

    @Test
    fun `given an own category without documents, when choosing delete, then the warning counts zero`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(7))

            // Then
            assertEquals(0, expectMostRecentItem().pendingDeletion!!.documentCount)
        }
    }

    @Test
    fun `given the delete warning, when the documents change, then the count follows`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.tryEmit(listOf(document("a", "Escritura", 6, 3)))

            // Then
            assertEquals(1, expectMostRecentItem().pendingDeletion!!.documentCount)
        }
    }

    @Test
    fun `given the delete warning, when dismissing it, then it closes and nothing is deleted`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteDismiss)

            // Then
            assertNull(expectMostRecentItem().pendingDeletion)
            assertTrue(repository.deleteCalls.isEmpty())
        }
    }

    @Test
    fun `given the delete warning, when confirming, then the category is deleted, the warning closes and the row is gone`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.pendingDeletion)
            assertEquals(listOf(UiText.DynamicString("Mascotas")), state.ownLabels())
            assertEquals(listOf(CategoryId(6)), repository.deleteCalls)
        }
    }

    @Test
    fun `given the storage fails, when confirming a delete, then an error message is sent and the warning stays for a retry`() = runTest {
        // Given
        withOwnCategories()
        repository.deleteFailure = DataError.Local.UNKNOWN
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

        viewModel.effects.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.category_delete_error)), awaitItem())
        }
        viewModel.uiState.test {
            val pending = expectMostRecentItem().pendingDeletion!!
            assertEquals(6L, pending.id)
            assertFalse(pending.isDeleting)
        }
    }

    @Test
    fun `given a delete in progress, when confirming again, then only one delete is made`() = runTest {
        // Given
        withOwnCategories()
        val gate = CompletableDeferred<Unit>()
        repository.deleteGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))
        viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

        // When
        viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)
        gate.complete(Unit)

        // Then
        assertEquals(1, repository.deleteCalls.size)
    }

    @Test
    fun `given the menu, the rename dialog and the delete warning are open, when the category disappears, then all three close`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(6))
        viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(6))
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            repository.categories.value = repository.categories.value.filterNot { it.id == CategoryId(6) }

            // Then
            val state = expectMostRecentItem()
            assertNull(state.menuCategoryId)
            assertNull(state.dialog)
            assertNull(state.pendingDeletion)
        }
    }

    @Test
    fun `given the create dialog is open, when an own category disappears, then the create dialog stays`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            repository.categories.value = repository.categories.value.filterNot { it.id == CategoryId(6) }

            // Then
            assertNotNull(expectMostRecentItem().dialog)
        }
    }

    @Test
    fun `given a delete in progress, when its documents move to Otros, then the warning keeps the count it showed`() = runTest {
        // Given
        withOwnCategories()
        documents.documents.tryEmit(listOf(document("a", "Escritura", 6, 3), document("b", "Seguro", 6, 2)))
        val gate = CompletableDeferred<Unit>()
        repository.deleteGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(6))
        viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            documents.documents.tryEmit(listOf(document("a", "Escritura", 5, 3), document("b", "Seguro", 5, 2)))

            // Then
            val pending = viewModel.uiState.value.pendingDeletion!!
            assertEquals(2, pending.documentCount)
            assertTrue(pending.isDeleting)
            gate.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given a predefined category, when opening its menu, then the menu opens for it`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnCategoryMenuClick(1))

            // Then
            assertEquals(1L, expectMostRecentItem().menuCategoryId)
        }
    }

    private fun predefined(type: PredefinedCategory, renamedTo: String? = null) =
        Category.Predefined(CategoryId(type.ordinal + 1L), type, renamedTo)

    private fun keepOnly(vararg categories: Category) {
        repository.categories.value = categories.toList()
    }

    @Test
    fun `given a predefined category not renamed, when choosing rename, then the dialog opens with its translated name and no icon picker`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnRenameClick(2))

            // Then
            val dialog = expectMostRecentItem().dialog!!
            assertEquals(2L, dialog.editingId)
            assertEquals("Trabajo", dialog.name)
            assertFalse(dialog.canPickIcon)
        }
    }

    @Test
    fun `given a predefined category already renamed, when choosing rename, then the dialog opens with the name the user chose`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.WORK, renamedTo = "Empleo"), predefined(PredefinedCategory.OTHER))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnRenameClick(2))

            // Then
            assertEquals("Empleo", expectMostRecentItem().dialog!!.name)
        }
    }

    @Test
    fun `given an own category, when choosing rename, then the dialog can pick the icon`() = runTest {
        // Given
        withOwnCategories()
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnRenameClick(6))

            // Then
            assertTrue(expectMostRecentItem().dialog!!.canPickIcon)
        }
    }

    @Test
    fun `given the rename dialog of a predefined category, when confirming a free name, then the row shows that name`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(2))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("Empleo"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.dialog)
            assertEquals(UiText.DynamicString("Empleo"), state.categories[1].label)
            assertEquals(1, repository.updateCalls.size)
        }
    }

    @Test
    fun `given the rename dialog of a predefined category, when confirming the translated name of another one, then the duplicate error shows`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnRenameClick(2))
        viewModel.onAction(CategoriesUiAction.OnNameChanged("salud"))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnSaveConfirm)

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_name_duplicate), expectMostRecentItem().dialog!!.error)
            assertTrue(repository.updateCalls.isEmpty())
        }
    }

    @Test
    fun `given several categories, when the screen opens, then none blocks its deletion`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertTrue(state.categories.all { it.deleteBlockedReason == null })
        }
    }

    @Test
    fun `given only one category left, when the screen opens, then its deletion is blocked because one must remain`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.WORK))
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(UiText.StringResource(CoreUiR.string.category_delete_blocked_last), state.categories.single().deleteBlockedReason)
        }
    }

    @Test
    fun `given only one category left, when choosing delete, then no warning opens`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.WORK))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))

            // Then
            expectNoEvents()
            assertNull(viewModel.uiState.value.pendingDeletion)
        }
    }

    @Test
    fun `given Otros with documents, when the screen opens, then only its deletion is blocked`() = runTest {
        // Given
        documents.documents.tryEmit(listOf(document("a", "Papel", 5, 1)))
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(
                UiText.StringResource(CoreUiR.string.category_delete_blocked_other_with_documents),
                state.categories.single { it.id == 5L }.deleteBlockedReason,
            )
            assertTrue(state.categories.filter { it.id != 5L }.all { it.deleteBlockedReason == null })
        }
    }

    @Test
    fun `given Otros renamed with documents, when the screen opens, then its deletion is still blocked`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.WORK), predefined(PredefinedCategory.OTHER, renamedTo = "Papeles"))
        documents.documents.tryEmit(listOf(document("a", "Papel", 5, 1)))
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertNotNull(state.categories.single { it.id == 5L }.deleteBlockedReason)
        }
    }

    @Test
    fun `given an empty Otros, when choosing delete, then the warning opens`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(5))

            // Then
            assertEquals(5L, expectMostRecentItem().pendingDeletion!!.id)
        }
    }

    @Test
    fun `given Otros with documents, when choosing delete, then no warning opens`() = runTest {
        // Given
        documents.documents.tryEmit(listOf(document("a", "Papel", 5, 1)))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(5))

            // Then
            expectNoEvents()
            assertNull(viewModel.uiState.value.pendingDeletion)
        }
    }

    @Test
    fun `given Otros renamed, when deleting a category with documents, then the warning names the renamed Otros as destination`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.WORK), predefined(PredefinedCategory.OTHER, renamedTo = "Papeles"))
        documents.documents.tryEmit(listOf(document("a", "Contrato", 2, 1)))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))

            // Then
            val pending = expectMostRecentItem().pendingDeletion!!
            assertEquals(UiText.DynamicString("Papeles"), pending.destinationName)
            assertFalse(pending.recreatesDestination)
        }
    }

    @Test
    fun `given Otros no longer exists, when deleting a category with documents, then the warning says Otros will be created again`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.IDENTITY), predefined(PredefinedCategory.WORK))
        documents.documents.tryEmit(listOf(document("a", "Contrato", 2, 1)))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))

            // Then
            val pending = expectMostRecentItem().pendingDeletion!!
            assertEquals(UiText.StringResource(CoreUiR.string.category_other), pending.destinationName)
            assertTrue(pending.recreatesDestination)
        }
    }

    @Test
    fun `given Otros no longer exists, when deleting a category without documents, then the warning does not mention creating Otros`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.IDENTITY), predefined(PredefinedCategory.WORK))
        val viewModel = viewModel()

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))

            // Then
            assertFalse(expectMostRecentItem().pendingDeletion!!.recreatesDestination)
        }
    }

    @Test
    fun `given the delete warning of a predefined category, when confirming, then it is deleted and the row is gone`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.pendingDeletion)
            assertEquals(4, state.categories.size)
            assertEquals(listOf(CategoryId(2)), repository.deleteCalls)
        }
    }

    @Test
    fun `given a delete in progress that recreates Otros, when Otros appears, then the warning keeps saying it will be created`() = runTest {
        // Given
        keepOnly(predefined(PredefinedCategory.IDENTITY), predefined(PredefinedCategory.WORK))
        documents.documents.tryEmit(listOf(document("a", "Contrato", 2, 1)))
        val gate = CompletableDeferred<Unit>()
        repository.deleteGate = gate
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnDeleteClick(2))
        viewModel.onAction(CategoriesUiAction.OnDeleteConfirm)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            repository.categories.value = repository.categories.value + predefined(PredefinedCategory.OTHER)

            // Then
            val pending = viewModel.uiState.value.pendingDeletion!!
            assertTrue(pending.recreatesDestination)
            gate.complete(Unit)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
