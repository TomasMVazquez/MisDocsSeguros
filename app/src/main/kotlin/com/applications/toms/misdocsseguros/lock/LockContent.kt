package com.applications.toms.misdocsseguros.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.R
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews

@Composable
internal fun LockContent(
    showError: Boolean,
    onUnlock: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = stringResource(R.string.lock_title), style = MaterialTheme.typography.titleLarge)
        Text(text = stringResource(R.string.lock_body), style = MaterialTheme.typography.bodyMedium)
        if (showError) {
            Text(
                text = stringResource(R.string.lock_error),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Button(onClick = onUnlock) {
            Text(text = stringResource(R.string.lock_unlock))
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun LockContentPreview() {
    AppTheme { LockContent(showError = false, onUnlock = {}) }
}

@PreviewLightDark
@Composable
private fun LockContentErrorPreview() {
    AppTheme { LockContent(showError = true, onUnlock = {}) }
}
