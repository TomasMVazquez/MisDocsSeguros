package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components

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
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CropBottomBar(
    frame: CropFrameUi,
    isSaving: Boolean,
    onAction: (CropUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding()) {
        if (isSaving) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        // The stage already announces the size, so TalkBack skips this copy.
        Text(
            text = stringResource(CoreUiR.string.crop_frame_description, frame.widthPercent, frame.heightPercent),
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
            TextButton(onClick = { onAction(CropUiAction.OnSkipClick) }, enabled = !isSaving) {
                Text(stringResource(CoreUiR.string.crop_skip))
            }
            Button(onClick = { onAction(CropUiAction.OnCropClick) }, enabled = !isSaving) {
                Text(stringResource(CoreUiR.string.crop_confirm))
            }
        }
    }
}
