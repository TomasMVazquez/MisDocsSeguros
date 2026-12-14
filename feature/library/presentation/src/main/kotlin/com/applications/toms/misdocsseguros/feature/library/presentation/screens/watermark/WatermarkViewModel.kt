package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkText
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.mappers.toWatermarkDocuments
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class WatermarkViewModel(
    private val documentIds: List<String>,
    private val savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    resolveDocumentPath: ResolveDocumentPathUseCase,
    private val prepareShare: PrepareShareUseCase,
    private val sweepShareFiles: SweepShareFilesUseCase,
) : ViewModel() {

    private val draft = combine(
        savedStateHandle.getStateFlow(KEY_TEXT, ""),
        savedStateHandle.getStateFlow(KEY_INCLUDE_DATE, false),
        savedStateHandle.getStateFlow(KEY_X, WatermarkLayout.DEFAULT_X),
        savedStateHandle.getStateFlow(KEY_Y, WatermarkLayout.DEFAULT_Y),
        savedStateHandle.getStateFlow(KEY_SIZE, WatermarkLayout.DEFAULT_SIZE),
    ) { text, includeDate, x, y, size -> WatermarkUiState(text = text, includeDate = includeDate, x = x, y = y, size = size) }

    private val style = combine(
        savedStateHandle.getStateFlow(KEY_ROTATION, WatermarkLayout.DEFAULT_ROTATION),
        savedStateHandle.getStateFlow(KEY_COLOR, WatermarkColor.WHITE.name),
        savedStateHandle.getStateFlow(KEY_TEXT_OPACITY, WatermarkLayout.MAX_TEXT_OPACITY),
        savedStateHandle.getStateFlow(KEY_LAYER_ENABLED, false),
        savedStateHandle.getStateFlow(KEY_LAYER_INTENSITY, WatermarkLayout.DEFAULT_SECURITY_LAYER),
    ) { rotation, color, opacity, layerEnabled, layerIntensity ->
        Style(rotation, WatermarkColor.entries.firstOrNull { it.name == color } ?: WatermarkColor.WHITE, opacity, layerEnabled, layerIntensity)
    }

    private val dateLabel = MutableStateFlow("")
    private val isPreparing = MutableStateFlow(false)

    private val _effects = Channel<WatermarkUiEffect>(Channel.BUFFERED)
    val effects: Flow<WatermarkUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<WatermarkUiState> = combine(
        combine(draft, style) { content, look ->
            content.copy(
                rotation = look.rotation,
                color = look.color,
                textOpacity = look.textOpacity,
                securityLayerEnabled = look.securityLayerEnabled,
                securityLayerIntensity = look.securityLayerIntensity,
            )
        },
        observeDocuments(),
        savedStateHandle.getStateFlow(KEY_INDEX, 0),
        dateLabel,
        isPreparing,
    ) { current, documents, index, label, preparing ->
        val shown = documents.toWatermarkDocuments(documentIds, resolveDocumentPath::invoke)
        current.copy(
            documents = shown,
            currentIndex = index.coerceIn(0, (shown.size - 1).coerceAtLeast(0)),
            dateLabel = label,
            isPreparing = preparing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = WatermarkUiState(),
    )

    private var shareLaunched = false
    private var shareJob: Job? = null

    fun onAction(action: WatermarkUiAction) {
        when (action) {
            is WatermarkUiAction.OnTextChanged -> savedStateHandle[KEY_TEXT] = WatermarkText.limit(action.text)
            is WatermarkUiAction.OnIncludeDateChanged -> savedStateHandle[KEY_INCLUDE_DATE] = action.include
            is WatermarkUiAction.OnDateLabelReady -> dateLabel.value = action.label
            is WatermarkUiAction.OnPositionChanged -> {
                savedStateHandle[KEY_X] = action.x
                savedStateHandle[KEY_Y] = action.y
            }
            is WatermarkUiAction.OnSizeChanged -> savedStateHandle[KEY_SIZE] = WatermarkLayout.clampSize(action.size)
            is WatermarkUiAction.OnRotationChanged -> savedStateHandle[KEY_ROTATION] = WatermarkLayout.clampRotation(action.degrees)
            is WatermarkUiAction.OnTextColorChanged -> savedStateHandle[KEY_COLOR] = action.color.name
            is WatermarkUiAction.OnTextOpacityChanged -> savedStateHandle[KEY_TEXT_OPACITY] = WatermarkLayout.clampTextOpacity(action.opacity)
            is WatermarkUiAction.OnSecurityLayerChanged -> savedStateHandle[KEY_LAYER_ENABLED] = action.enabled
            is WatermarkUiAction.OnSecurityLayerIntensityChanged ->
                savedStateHandle[KEY_LAYER_INTENSITY] = WatermarkLayout.clampSecurityLayer(action.intensity)
            WatermarkUiAction.OnPreviousDocumentClick -> moveDocument(-1)
            WatermarkUiAction.OnNextDocumentClick -> moveDocument(1)
            WatermarkUiAction.OnShareClick -> share()
            WatermarkUiAction.OnBackClick -> goBack()
            WatermarkUiAction.OnScreenResumed -> sweepAfterShare()
            WatermarkUiAction.OnShareLaunched -> shareLaunched = true
        }
    }

    private fun moveDocument(step: Int) {
        val last = (uiState.value.documents.size - 1).coerceAtLeast(0)
        savedStateHandle[KEY_INDEX] = (uiState.value.currentIndex + step).coerceIn(0, last)
    }

    private fun share() {
        val state = uiState.value
        val watermark = state.watermark
        if (!state.canShare || watermark == null) return
        isPreparing.value = true
        shareJob = viewModelScope.launch {
            val result = prepareShare(state.documents.mapTo(LinkedHashSet()) { DocumentId(it.id) }, watermark)
            isPreparing.value = false
            when (result) {
                is Result.Success -> _effects.send(WatermarkUiEffect.LaunchShare(result.data))
                is Result.Failure -> _effects.send(WatermarkUiEffect.ShowError(UiText.StringResource(CoreUiR.string.watermark_share_error)))
            }
        }
    }

    private fun goBack() {
        val preparing = shareJob?.takeIf { it.isActive }
        preparing?.cancel()
        isPreparing.value = false
        // Cancelling mid-copy can leave finished copies behind.
        if (preparing != null) viewModelScope.launch { sweepShareFiles() }
        viewModelScope.launch { _effects.send(WatermarkUiEffect.NavigateBack) }
    }

    private fun sweepAfterShare() {
        if (!shareLaunched) return
        shareLaunched = false
        viewModelScope.launch { sweepShareFiles() }
    }

    private data class Style(
        val rotation: Float,
        val color: WatermarkColor,
        val textOpacity: Float,
        val securityLayerEnabled: Boolean,
        val securityLayerIntensity: Float,
    )

    private companion object {
        const val KEY_TEXT = "text"
        const val KEY_INCLUDE_DATE = "include_date"
        const val KEY_X = "x"
        const val KEY_Y = "y"
        const val KEY_SIZE = "size"
        const val KEY_ROTATION = "rotation"
        const val KEY_COLOR = "color"
        const val KEY_TEXT_OPACITY = "text_opacity"
        const val KEY_LAYER_ENABLED = "layer_enabled"
        const val KEY_LAYER_INTENSITY = "layer_intensity"
        const val KEY_INDEX = "index"
    }
}
