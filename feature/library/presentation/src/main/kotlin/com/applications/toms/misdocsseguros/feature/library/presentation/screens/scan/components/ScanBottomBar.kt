package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun ScanBottomBar(
    state: ScanUiState,
    onAction: (ScanUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding()) {
        if (state.isProcessing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        // The stage already announces the coverage, so TalkBack skips this copy.
        Text(
            text = stringResource(CoreUiR.string.scan_frame_description, state.coverageWidthPercent, state.coverageHeightPercent),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MaterialTheme.spacing.small)
                .clearAndSetSemantics { },
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { onAction(ScanUiAction.OnSkipClick) }, enabled = !state.isProcessing) {
                Text(stringResource(CoreUiR.string.scan_skip))
            }
            Button(onClick = { onAction(ScanUiAction.OnScanClick) }, enabled = !state.isProcessing) {
                Text(stringResource(CoreUiR.string.scan_confirm))
            }
        }
    }
}
