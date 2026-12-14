package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun PagesBottomBar(enabled: Boolean, onAction: (PagesUiAction) -> Unit, modifier: Modifier = Modifier) {
    BottomAppBar(modifier = modifier) {
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
        TextButton(onClick = { onAction(PagesUiAction.OnAddPageClick) }, enabled = enabled) {
            Text(stringResource(CoreUiR.string.scan_add_page))
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = { onAction(PagesUiAction.OnFinishClick) }, enabled = enabled) {
            Text(stringResource(CoreUiR.string.scan_finish))
        }
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
    }
}

@PreviewLightDark
@Composable
private fun PagesBottomBarPreview() {
    AppTheme { PagesBottomBar(enabled = true, onAction = {}) }
}
