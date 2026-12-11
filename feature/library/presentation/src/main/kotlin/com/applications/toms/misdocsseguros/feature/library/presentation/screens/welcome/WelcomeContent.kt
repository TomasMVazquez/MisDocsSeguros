package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeStep
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiState

@Composable
fun WelcomeContent(
    state: WelcomeUiState,
    hasScreenLock: Boolean,
    onAction: (WelcomeUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (state.step) {
                WelcomeStep.Intro -> {
                    Text(
                        text = stringResource(R.string.welcome_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.unlock_description),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    UnlockAvailability(hasScreenLock = hasScreenLock)
                    Button(
                        onClick = { onAction(WelcomeUiAction.OnActivateClick) },
                        enabled = hasScreenLock,
                    ) {
                        Text(text = stringResource(R.string.unlock_activate))
                    }
                    TextButton(onClick = { onAction(WelcomeUiAction.OnNotNowClick) }) {
                        Text(text = stringResource(R.string.welcome_not_now))
                    }
                }
                WelcomeStep.Notice -> {
                    Text(
                        text = stringResource(R.string.unlock_notice_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.unlock_notice_body),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = { onAction(WelcomeUiAction.OnConfirmActivateClick) },
                        enabled = hasScreenLock,
                    ) {
                        Text(text = stringResource(R.string.unlock_confirm_activate))
                    }
                    TextButton(onClick = { onAction(WelcomeUiAction.OnBackClick) }) {
                        Text(text = stringResource(R.string.welcome_back))
                    }
                }
            }
        }
    }
}

@Composable
internal fun UnlockAvailability(hasScreenLock: Boolean) {
    if (!hasScreenLock) {
        Text(
            text = stringResource(R.string.unlock_requires_screen_lock),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@PreviewLightDark
@Composable
private fun WelcomeIntroPreview() {
    AppTheme { WelcomeContent(state = WelcomeUiState(), hasScreenLock = true, onAction = {}) }
}

@PreviewLightDark
@Composable
private fun WelcomeIntroNoScreenLockPreview() {
    AppTheme { WelcomeContent(state = WelcomeUiState(), hasScreenLock = false, onAction = {}) }
}

@PreviewLightDark
@Composable
private fun WelcomeNoticePreview() {
    AppTheme { WelcomeContent(state = WelcomeUiState(step = WelcomeStep.Notice), hasScreenLock = true, onAction = {}) }
}
