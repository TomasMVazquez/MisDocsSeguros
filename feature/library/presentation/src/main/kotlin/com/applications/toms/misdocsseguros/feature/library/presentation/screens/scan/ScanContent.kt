package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components.ScanBottomBar
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components.ScanStage
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanContent(
    state: ScanUiState,
    onAction: (ScanUiAction) -> Unit,
    screenState: ScanState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(screenState.snackbarHostState) },
        topBar = {
            AppTopBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(ScanUiAction.OnCancelClick) }, enabled = !state.isProcessing) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_cancel),
                        )
                    }
                },
                title = { Text(text = stringResource(CoreUiR.string.scan_title), modifier = Modifier.semantics { heading() }) },
            )
        },
        bottomBar = { ScanBottomBar(state = state, onAction = onAction) },
    ) { innerPadding ->
        ScanStage(
            state = state,
            screenState = screenState,
            onAction = onAction,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun ScanContentPreview() {
    AppTheme {
        ScanContent(
            state = ScanUiState(photoUri = "", quad = QuadMath.default(), coverageWidthPercent = 90, coverageHeightPercent = 90),
            onAction = {},
            screenState = rememberScanState(),
        )
    }
}
