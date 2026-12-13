package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components.CropBottomBar
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components.CropStage
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropContent(
    state: CropUiState,
    onAction: (CropUiAction) -> Unit,
    screenState: CropState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(screenState.snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(CropUiAction.OnCancelClick) }, enabled = !state.isSaving) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_cancel),
                        )
                    }
                },
                title = { Text(text = stringResource(CoreUiR.string.crop_title), modifier = Modifier.semantics { heading() }) },
            )
        },
        bottomBar = { CropBottomBar(frame = state.frame, isSaving = state.isSaving, onAction = onAction) },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            CropStage(
                photoUri = state.photoUri,
                frame = state.frame,
                screenState = screenState,
                onAction = onAction,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun CropContentPreview() {
    AppTheme {
        CropContent(
            state = CropUiState(photoUri = "", frame = CropFrameUi(0.1f, 0.14f, 0.82f, 0.78f, 72, 64)),
            onAction = {},
            screenState = rememberCropState(),
        )
    }
}
