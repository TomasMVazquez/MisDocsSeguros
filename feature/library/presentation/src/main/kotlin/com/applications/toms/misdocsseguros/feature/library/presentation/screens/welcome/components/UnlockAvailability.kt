package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.R

@Composable
internal fun UnlockAvailability(hasScreenLock: Boolean, modifier: Modifier = Modifier) {
    if (!hasScreenLock) {
        Text(
            modifier = modifier,
            text = stringResource(R.string.unlock_requires_screen_lock),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@PreviewLightDark
@Composable
private fun UnlockAvailabilityPreview() {
    AppTheme { UnlockAvailability(hasScreenLock = false) }
}
