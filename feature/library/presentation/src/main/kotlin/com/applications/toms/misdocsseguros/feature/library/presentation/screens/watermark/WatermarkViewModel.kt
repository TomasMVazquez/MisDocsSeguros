package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WatermarkViewModel(
    private val documentIds: List<String>,
    private val savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    resolveDocumentPath: ResolveDocumentPathUseCase,
    private val prepareShare: PrepareShareUseCase,
    private val sweepShareFiles: SweepShareFilesUseCase,
) : ViewModel() {

    val uiState: StateFlow<WatermarkUiState> = MutableStateFlow(WatermarkUiState())
    val effects: Flow<WatermarkUiEffect> = kotlinx.coroutines.flow.emptyFlow()

    fun onAction(action: WatermarkUiAction): Unit = TODO("TDD RED")
}
