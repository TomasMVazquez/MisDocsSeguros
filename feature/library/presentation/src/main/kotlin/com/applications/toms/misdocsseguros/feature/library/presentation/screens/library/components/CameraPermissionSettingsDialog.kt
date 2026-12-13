package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.AlertDialog
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews

@Composable
internal fun CameraPermissionSettingsDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(CoreUiR.string.camera_permission_settings_title)) },
        text = { Text(stringResource(CoreUiR.string.camera_permission_settings_body)) },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CoreUiR.string.action_cancel)) }
        },
        confirmButton = {
            TextButton(onClick = onOpenSettings) { Text(stringResource(CoreUiR.string.camera_open_settings)) }
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun CameraPermissionSettingsDialogPreview() {
    AppTheme { CameraPermissionSettingsDialog(onOpenSettings = {}, onDismiss = {}) }
}
