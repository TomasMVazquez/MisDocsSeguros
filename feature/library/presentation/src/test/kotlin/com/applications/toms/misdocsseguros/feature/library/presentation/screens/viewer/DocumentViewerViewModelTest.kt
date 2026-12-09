package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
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
    private val dni = DocumentFile(document("abc", "DNI", categoryId = 1, createdAtMillis = 0), "/data/files/documents/abc.jpg")

    private fun viewModel() = DocumentViewerViewModel("abc", OpenDocumentUseCase(repository))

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
        viewModel.onAction(DocumentViewerUiAction.OnImageLoadFailed)

        // Then
        assertEquals(DocumentViewerUiState(name = "DNI", content = ViewerContent.Error), viewModel.uiState.value)
    }

    @Test
    fun `given a shown image, when tapping it twice, then the bar hides and comes back`() = runTest {
        // Given
        repository.openResult = Result.Success(dni)
        val viewModel = viewModel()

        // When
        viewModel.onAction(DocumentViewerUiAction.OnImageTap)
        val afterFirstTap = viewModel.uiState.value.areBarsVisible
        viewModel.onAction(DocumentViewerUiAction.OnImageTap)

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
}
