package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkText
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeShareFileStore
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.document
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkDocumentUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class WatermarkViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDocumentRepository()
    private val shareStore = FakeShareFileStore()
    private val dni = document("a", "DNI", categoryId = 1, createdAtMillis = 0)
    private val payslip = document("b", "Nómina", categoryId = 1, createdAtMillis = 1)
    private val contract = document("c", "Contrato", categoryId = 2, createdAtMillis = 2)

    private fun viewModel(
        ids: List<String> = listOf("a", "b"),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): WatermarkViewModel {
        repository.documents.tryEmit(listOf(dni, payslip, contract))
        return WatermarkViewModel(
            documentIds = ids,
            savedStateHandle = savedStateHandle,
            observeDocuments = ObserveDocumentsUseCase(repository),
            resolveDocumentPath = ResolveDocumentPathUseCase(FakeDocumentFileLocator()),
            prepareShare = PrepareShareUseCase(repository, shareStore),
            sweepShareFiles = SweepShareFilesUseCase(shareStore),
        )
    }

    private fun WatermarkViewModel.type(text: String) = onAction(WatermarkUiAction.OnTextChanged(text))

    @Test
    fun `given two documents to share, when the screen opens, then it shows them in that order with their names and previews and no watermark yet`() = runTest {
        // When
        val state = viewModel(ids = listOf("b", "a")).uiState.value

        // Then
        assertEquals(
            listOf(
                WatermarkDocumentUi("b", "Nómina", "/data/files/documents/b.jpg"),
                WatermarkDocumentUi("a", "DNI", "/data/files/documents/a.jpg"),
            ),
            state.documents,
        )
        assertEquals(0, state.currentIndex)
        assertEquals("", state.text)
        assertNull(state.label)
        assertFalse(state.canShare)
        assertEquals(WatermarkLayout.DEFAULT_X, state.x, 0f)
        assertEquals(WatermarkLayout.DEFAULT_SIZE, state.size, 0f)
    }

    @Test
    fun `given a document deleted meanwhile, when the screen opens, then only the existing ones are listed`() = runTest {
        // When
        val state = viewModel(ids = listOf("a", "gone")).uiState.value

        // Then
        assertEquals(listOf("a"), state.documents.map { it.id })
    }

    @Test
    fun `given some typed text, when it changes, then the label shows it and sharing is allowed`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.type("  Solo alquiler ")

        // Then
        val state = viewModel.uiState.value
        assertEquals("Solo alquiler", state.label)
        assertTrue(state.canShare)
    }

    @Test
    fun `given only spaces, when sharing, then it is not allowed and nothing is prepared`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("   ")

        // When
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        // Then
        assertFalse(viewModel.uiState.value.canShare)
        assertTrue(shareStore.watermarked.isEmpty())
    }

    @Test
    fun `given a text over the limit, when it changes, then it is cut at the limit`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.type("a".repeat(WatermarkText.MAX_LENGTH + 5))

        // Then
        assertEquals(WatermarkText.MAX_LENGTH, viewModel.uiState.value.text.length)
    }

    @Test
    fun `given the date option and today's label, when both are set, then the label ends with the date`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")

        // When
        viewModel.onAction(WatermarkUiAction.OnDateLabelReady("14/12/2026"))
        viewModel.onAction(WatermarkUiAction.OnIncludeDateChanged(true))

        // Then
        assertEquals("Solo alquiler · 14/12/2026", viewModel.uiState.value.label)
    }

    @Test
    fun `given a position and a size, when they change, then the state holds them and the size stays in range`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(WatermarkUiAction.OnPositionChanged(0.2f, 0.8f))
        viewModel.onAction(WatermarkUiAction.OnSizeChanged(5f))

        // Then
        val state = viewModel.uiState.value
        assertEquals(0.2f, state.x, 0f)
        assertEquals(0.8f, state.y, 0f)
        assertEquals(WatermarkLayout.MAX_SIZE, state.size, 0f)
    }

    @Test
    fun `given a new screen, when it opens, then the style is the plain white watermark without layer`() = runTest {
        // When
        val state = viewModel().uiState.value

        // Then
        assertEquals(0f, state.rotation, 0f)
        assertEquals(WatermarkColor.WHITE, state.color)
        assertEquals(1f, state.textOpacity, 0f)
        assertFalse(state.securityLayerEnabled)
        assertEquals(0.25f, state.securityLayerIntensity, 0f)
    }

    @Test
    fun `given style values, when they change, then the state holds them and out of range ones land on the limit`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(WatermarkUiAction.OnRotationChanged(-300f))
        viewModel.onAction(WatermarkUiAction.OnTextColorChanged(WatermarkColor.BLUE))
        viewModel.onAction(WatermarkUiAction.OnTextOpacityChanged(0f))
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerIntensityChanged(0.9f))

        // Then
        val state = viewModel.uiState.value
        assertEquals(-90f, state.rotation, 0f)
        assertEquals(WatermarkColor.BLUE, state.color)
        assertEquals(0.2f, state.textOpacity, 0f)
        assertEquals(0.5f, state.securityLayerIntensity, 0f)
    }

    @Test
    fun `given a style and the security layer on, when sharing two documents, then both copies carry the style and the layer`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        viewModel.onAction(WatermarkUiAction.OnRotationChanged(15f))
        viewModel.onAction(WatermarkUiAction.OnTextColorChanged(WatermarkColor.RED))
        viewModel.onAction(WatermarkUiAction.OnTextOpacityChanged(0.6f))
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerChanged(true))
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerIntensityChanged(0.4f))

        // When
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        // Then
        val expected = Watermark("Solo alquiler", 0.5f, 0.5f, 0.05f, 15f, WatermarkColor.RED, 0.6f, 0.4f)
        assertEquals(listOf(expected, expected), shareStore.watermarked.map { it.third })
    }

    @Test
    fun `given the security layer switched off after setting its intensity, when sharing, then the copies have no layer`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerChanged(true))
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerIntensityChanged(0.4f))
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerChanged(false))

        // When
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        // Then
        assertNull(shareStore.watermarked.first().third.securityLayer)
        assertEquals(0.4f, viewModel.uiState.value.securityLayerIntensity, 0f)
    }

    @Test
    fun `given the security layer on and no text, when sharing, then it is not allowed because the layer does not replace the mark`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(WatermarkUiAction.OnSecurityLayerChanged(true))

        // When
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        // Then
        assertFalse(viewModel.uiState.value.canShare)
        assertTrue(shareStore.watermarked.isEmpty())
    }

    @Test
    fun `given a style and the layer chosen, when the screen is recreated with the saved state, then everything is kept`() = runTest {
        // Given
        val saved = SavedStateHandle()
        val first = viewModel(savedStateHandle = saved)
        first.onAction(WatermarkUiAction.OnRotationChanged(30f))
        first.onAction(WatermarkUiAction.OnTextColorChanged(WatermarkColor.GREY))
        first.onAction(WatermarkUiAction.OnTextOpacityChanged(0.5f))
        first.onAction(WatermarkUiAction.OnSecurityLayerChanged(true))
        first.onAction(WatermarkUiAction.OnSecurityLayerIntensityChanged(0.3f))

        // When
        val state = viewModel(savedStateHandle = saved).uiState.value

        // Then
        assertEquals(30f, state.rotation, 0f)
        assertEquals(WatermarkColor.GREY, state.color)
        assertEquals(0.5f, state.textOpacity, 0f)
        assertTrue(state.securityLayerEnabled)
        assertEquals(0.3f, state.securityLayerIntensity, 0f)
    }

    @Test
    fun `given three documents, when paging, then the index stays within them`() = runTest {
        // Given
        val viewModel = viewModel(ids = listOf("a", "b", "c"))

        // When
        viewModel.onAction(WatermarkUiAction.OnPreviousDocumentClick)
        val atStart = viewModel.uiState.value.currentIndex
        repeat(5) { viewModel.onAction(WatermarkUiAction.OnNextDocumentClick) }

        // Then
        assertEquals(0, atStart)
        assertEquals(2, viewModel.uiState.value.currentIndex)
    }

    @Test
    fun `given a watermark for two documents, when sharing, then both copies carry the same watermark and the share launches`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        viewModel.onAction(WatermarkUiAction.OnPositionChanged(0.3f, 0.7f))
        viewModel.onAction(WatermarkUiAction.OnSizeChanged(0.06f))

        viewModel.effects.test {
            // When
            viewModel.onAction(WatermarkUiAction.OnShareClick)

            // Then
            assertEquals(
                WatermarkUiEffect.LaunchShare(
                    listOf(
                        ShareFile("content://share/marked/DNI.jpg", "DNI.jpg", "image/jpeg"),
                        ShareFile("content://share/marked/Nómina.jpg", "Nómina.jpg", "image/jpeg"),
                    ),
                ),
                awaitItem(),
            )
        }
        val expected = Watermark("Solo alquiler", 0.3f, 0.7f, 0.06f)
        assertEquals(listOf(expected, expected), shareStore.watermarked.map { it.third })
        assertFalse(viewModel.uiState.value.isPreparing)
    }

    @Test
    fun `given a copy that fails, when sharing, then the error shows, the text is kept and sharing can be tried again`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        shareStore.failure = DataError.Local.DISK_FULL

        viewModel.effects.test {
            // When
            viewModel.onAction(WatermarkUiAction.OnShareClick)

            // Then
            assertEquals(WatermarkUiEffect.ShowError(UiText.StringResource(CoreUiR.string.watermark_share_error)), awaitItem())
        }
        val state = viewModel.uiState.value
        assertEquals("Solo alquiler", state.text)
        assertTrue(state.canShare)
        assertFalse(state.isPreparing)
    }

    @Test
    fun `given copies being prepared, when pressing share again, then it prepares once and the buttons are off`() = runTest {
        // Given
        val viewModel = viewModel(ids = listOf("a"))
        viewModel.type("Solo alquiler")
        shareStore.gate = CompletableDeferred()

        // When
        viewModel.onAction(WatermarkUiAction.OnShareClick)
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        // Then
        val state = viewModel.uiState.value
        assertTrue(state.isPreparing)
        assertFalse(state.canShare)
        shareStore.gate!!.complete(Unit)
        assertEquals(1, shareStore.watermarked.size)
    }

    @Test
    fun `given a share was launched, when the screen resumes twice, then the shared copies are swept once`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        viewModel.onAction(WatermarkUiAction.OnShareClick)
        viewModel.onAction(WatermarkUiAction.OnShareLaunched)

        // When
        viewModel.onAction(WatermarkUiAction.OnScreenResumed)
        viewModel.onAction(WatermarkUiAction.OnScreenResumed)

        // Then
        assertEquals(1, shareStore.clearCalls)
    }

    @Test
    fun `given no share was launched, when the screen resumes, then nothing is swept`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(WatermarkUiAction.OnScreenResumed)

        // Then
        assertEquals(0, shareStore.clearCalls)
    }

    @Test
    fun `given copies being prepared, when going back, then it stays and keeps preparing`() = runTest {
        // Given
        val viewModel = viewModel(ids = listOf("a"))
        viewModel.type("Solo alquiler")
        shareStore.gate = CompletableDeferred()
        viewModel.onAction(WatermarkUiAction.OnShareClick)

        viewModel.effects.test {
            // When
            viewModel.onAction(WatermarkUiAction.OnBackClick)

            // Then
            expectNoEvents()
        }
        assertTrue(viewModel.uiState.value.isPreparing)
        assertEquals(0, shareStore.clearCalls)
    }

    @Test
    fun `given nothing is being prepared, when going back, then it navigates back`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(WatermarkUiAction.OnBackClick)

            // Then
            assertEquals(WatermarkUiEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given a share was launched, when the screen resumes, then it navigates back once`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.type("Solo alquiler")
        viewModel.onAction(WatermarkUiAction.OnShareClick)
        viewModel.onAction(WatermarkUiAction.OnShareLaunched)

        viewModel.effects.test {
            skipItems(1)
            // When
            viewModel.onAction(WatermarkUiAction.OnScreenResumed)
            viewModel.onAction(WatermarkUiAction.OnScreenResumed)

            // Then
            assertEquals(WatermarkUiEffect.NavigateBack, awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `given no share was launched, when the screen resumes, then it does not navigate back`() = runTest {
        // Given
        val viewModel = viewModel()

        viewModel.effects.test {
            // When
            viewModel.onAction(WatermarkUiAction.OnScreenResumed)

            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `given a typed watermark, when the screen is rebuilt with the saved state, then text, date option, position, size and document are kept`() = runTest {
        // Given
        val saved = SavedStateHandle()
        val first = viewModel(ids = listOf("a", "b"), savedStateHandle = saved)
        first.type("Solo alquiler")
        first.onAction(WatermarkUiAction.OnIncludeDateChanged(true))
        first.onAction(WatermarkUiAction.OnPositionChanged(0.25f, 0.75f))
        first.onAction(WatermarkUiAction.OnSizeChanged(0.07f))
        first.onAction(WatermarkUiAction.OnNextDocumentClick)

        // When
        val rebuilt = viewModel(ids = listOf("a", "b"), savedStateHandle = saved).uiState.value

        // Then
        assertEquals("Solo alquiler", rebuilt.text)
        assertTrue(rebuilt.includeDate)
        assertEquals(0.25f, rebuilt.x, 0f)
        assertEquals(0.75f, rebuilt.y, 0f)
        assertEquals(0.07f, rebuilt.size, 0f)
        assertEquals(1, rebuilt.currentIndex)
    }
}
