package com.applications.toms.misdocsseguros.feature.library.presentation.share

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.AddDocumentOption
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** The same sheet as «Add», asking how to share: untouched or with a watermark. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShareOptionsSheet(onAction: (OnShareOptionsAction) -> Unit) {
    ModalBottomSheet(onDismissRequest = { onAction(OnShareOptionsAction.OnDismiss) }) {
        Text(
            text = stringResource(CoreUiR.string.share_options_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacing.large)
                .semantics { heading() },
        )
        AddDocumentOption(
            label = stringResource(CoreUiR.string.share_options_as_is),
            iconRes = CoreUiR.drawable.ic_share,
            onClick = { onAction(OnShareOptionsAction.OnAsIs) },
        )
        AddDocumentOption(
            label = stringResource(CoreUiR.string.share_options_with_watermark),
            iconRes = CoreUiR.drawable.ic_watermark,
            onClick = { onAction(OnShareOptionsAction.OnWithWatermark) },
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.large),
        )
    }
}

@PreviewLightDark
@Composable
private fun ShareOptionsSheetPreview() {
    AppTheme { ShareOptionsSheet(onAction = {}) }
}
