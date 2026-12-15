package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.components.EnableUnlockDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.components.SettingsLinkRow
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.unlock.components.UnlockAvailability
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    hasScreenLock: Boolean,
    snackbarHostState: SnackbarHostState,
    onAction: (SettingsUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                title = { Text(stringResource(CoreUiR.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(SettingsUiAction.OnBackClick) }) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.settings_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = state.lockEnabled,
                        enabled = hasScreenLock,
                        role = Role.Switch,
                        onValueChange = { onAction(SettingsUiAction.OnUnlockToggle(it)) },
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(CoreUiR.string.unlock_activate),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(CoreUiR.string.unlock_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // The row owns the tap and the focus; the switch only shows the state.
                Switch(
                    checked = state.lockEnabled,
                    onCheckedChange = null,
                    enabled = hasScreenLock,
                )
            }
            UnlockAvailability(hasScreenLock = hasScreenLock)
            Text(
                text = stringResource(CoreUiR.string.unlock_notice_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SettingsLinkRow(
                title = stringResource(CoreUiR.string.settings_privacy_policy),
                onClick = { onAction(SettingsUiAction.OnPrivacyPolicyClick) },
            )
            SettingsLinkRow(
                title = stringResource(CoreUiR.string.settings_terms_of_use),
                onClick = { onAction(SettingsUiAction.OnTermsOfUseClick) },
            )
        }
    }

    if (state.showEnableNotice) {
        EnableUnlockDialog(
            onConfirm = { onAction(SettingsUiAction.OnEnableConfirm(hasScreenLock)) },
            onDismiss = { onAction(SettingsUiAction.OnEnableDismiss) },
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsOffPreview() {
    AppTheme { SettingsContent(state = SettingsUiState(), hasScreenLock = true, snackbarHostState = SnackbarHostState(), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun SettingsOnPreview() {
    AppTheme { SettingsContent(state = SettingsUiState(lockEnabled = true), hasScreenLock = true, snackbarHostState = SnackbarHostState(), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun SettingsNoScreenLockPreview() {
    AppTheme { SettingsContent(state = SettingsUiState(), hasScreenLock = false, snackbarHostState = SnackbarHostState(), onAction = {}) }
}
