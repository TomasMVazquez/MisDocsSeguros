package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CategoriesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCategoryRepository()
    private val predefinedNames = listOf("Identidad", "Trabajo", "Vehículo", "Salud", "Otros")

    private fun viewModel() = CategoriesViewModel(
        ObserveCategoriesUseCase(repository),
        CreateCategoryUseCase(repository),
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
                    UiText.StringResource(R.string.category_identity),
                    UiText.StringResource(R.string.category_work),
                    UiText.StringResource(R.string.category_vehicle),
                    UiText.StringResource(R.string.category_health),
                    UiText.StringResource(R.string.category_other),
                ),
                state.predefined.map { it.label },
            )
            assertTrue(state.custom.isEmpty())
            assertNull(state.createDialog)
        }
    }

    @Test
    fun `given own categories, when the screen opens, then they are listed apart with the name as written`() = runTest {
        // Given
        repository.categories.value = repository.categories.value + Category.Custom(CategoryId(6), "Mascotas", CategoryIcon.PETS)
        val viewModel = viewModel()

        viewModel.uiState.test {
            // When
            val state = expectMostRecentItem()

            // Then
            assertEquals(5, state.predefined.size)
            assertEquals(listOf(UiText.DynamicString("Mascotas")), state.custom.map { it.label })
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
            val dialog = expectMostRecentItem().createDialog!!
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
            viewModel.onAction(CategoriesUiAction.OnCreateDismiss)

            // Then
            assertNull(expectMostRecentItem().createDialog)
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
            val dialog = expectMostRecentItem().createDialog!!
            assertEquals("Mascotas", dialog.name)
            assertEquals(CategoryIcon.PETS, dialog.icon)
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
            assertEquals(30, expectMostRecentItem().createDialog!!.name.length)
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
            viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

            // Then
            val state = expectMostRecentItem()
            assertNull(state.createDialog)
            assertEquals(listOf(UiText.DynamicString("Hogar")), state.custom.map { it.label })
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
            viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

            // Then
            assertEquals(UiText.StringResource(R.string.category_name_required), expectMostRecentItem().createDialog!!.error)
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
            viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

            // Then
            assertEquals(UiText.StringResource(R.string.category_name_duplicate), expectMostRecentItem().createDialog!!.error)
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
            viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

            // Then
            assertEquals(UiText.StringResource(R.string.category_name_duplicate), expectMostRecentItem().createDialog!!.error)
        }
    }

    @Test
    fun `given an error is showing, when typing again, then the error clears`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(CategoriesUiAction.OnCreateClick)
        viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

        viewModel.uiState.test {
            expectMostRecentItem()

            // When
            viewModel.onAction(CategoriesUiAction.OnNameChanged("H"))

            // Then
            assertNull(expectMostRecentItem().createDialog!!.error)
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
            viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

            // Then
            assertEquals(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_create_error)), awaitItem())
        }
        viewModel.uiState.test {
            val dialog = expectMostRecentItem().createDialog!!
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
        viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

        // When
        viewModel.onAction(CategoriesUiAction.OnCreateConfirm)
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
        viewModel.onAction(CategoriesUiAction.OnCreateConfirm)

        viewModel.uiState.test {
            // When
            viewModel.onAction(CategoriesUiAction.OnCreateDismiss)

            // Then
            assertNotNull(expectMostRecentItem().createDialog)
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
}
