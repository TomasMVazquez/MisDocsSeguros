package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.SharePreparingIndicator
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.DocumentPager
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.SecurityLayerSection
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkColorRow
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkDateCheckbox
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkOpacitySlider
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkRotationSlider
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkField
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkPreview
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components.WatermarkSizeSlider
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkDocumentUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
fun WatermarkContent(
    state: WatermarkUiState,
    onAction: (WatermarkUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(WatermarkUiAction.OnBackClick) }) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_back),
                        )
                    }
                },
                title = { Text(text = stringResource(CoreUiR.string.watermark_title), modifier = Modifier.semantics { heading() }) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            if (state.isPreparing) SharePreparingIndicator()
            WatermarkPreview(state = state, onAction = onAction)
            val shown = state.documents.getOrNull(state.currentIndex)
            if (shown != null && state.documents.size > 1) {
                DocumentPager(name = shown.name, index = state.currentIndex, count = state.documents.size, onAction = onAction)
            }
            WatermarkField(text = state.text, onTextChange = { onAction(WatermarkUiAction.OnTextChanged(it)) })
            WatermarkSizeSlider(size = state.size, onSizeChange = { onAction(WatermarkUiAction.OnSizeChanged(it)) })
            WatermarkRotationSlider(degrees = state.rotation, onDegreesChange = { onAction(WatermarkUiAction.OnRotationChanged(it)) })
            WatermarkColorRow(selected = state.color, onColorSelected = { onAction(WatermarkUiAction.OnTextColorChanged(it)) })
            WatermarkOpacitySlider(opacity = state.textOpacity, onOpacityChange = { onAction(WatermarkUiAction.OnTextOpacityChanged(it)) })
            SecurityLayerSection(
                enabled = state.securityLayerEnabled,
                intensity = state.securityLayerIntensity,
                onEnabledChange = { onAction(WatermarkUiAction.OnSecurityLayerChanged(it)) },
                onIntensityChange = { onAction(WatermarkUiAction.OnSecurityLayerIntensityChanged(it)) },
            )
            WatermarkDateCheckbox(checked = state.includeDate, onCheckedChange = { onAction(WatermarkUiAction.OnIncludeDateChanged(it)) })
            Button(
                onClick = { onAction(WatermarkUiAction.OnShareClick) },
                enabled = state.canShare,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val count = state.documents.size
                Text(if (count > 1) stringResource(CoreUiR.string.library_share_count, count) else stringResource(CoreUiR.string.library_share))
            }
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun WatermarkContentPreview() {
    AppTheme {
        WatermarkContent(
            state = WatermarkUiState(
                documents = listOf(WatermarkDocumentUi("a", "DNI", null), WatermarkDocumentUi("b", "Nómina", null)),
                text = "Solo para alquiler",
                includeDate = true,
                dateLabel = "14/12/2026",
            ),
            onAction = {},
        )
    }
}
