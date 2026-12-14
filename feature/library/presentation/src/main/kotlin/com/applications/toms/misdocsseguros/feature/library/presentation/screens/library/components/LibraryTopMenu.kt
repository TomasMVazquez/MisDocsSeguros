package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun LibraryTopMenu(expanded: Boolean, canShareMany: Boolean, canCreatePdf: Boolean, onAction: (LibraryUiAction) -> Unit) {
    Box {
        IconButton(onClick = { onAction(LibraryUiAction.OnTopMenuClick) }) {
            Icon(
                painter = painterResource(CoreUiR.drawable.ic_more_vert),
                contentDescription = stringResource(CoreUiR.string.document_card_more_options_action),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { onAction(LibraryUiAction.OnTopMenuDismiss) }) {
            DropdownMenuItem(
                text = { Text(stringResource(CoreUiR.string.library_menu_categories)) },
                onClick = { onAction(LibraryUiAction.OnCategoriesClick) },
            )
            TopMenuItem(
                label = stringResource(CoreUiR.string.library_menu_share_many),
                disabledHint = stringResource(CoreUiR.string.library_menu_share_many_disabled).takeUnless { canShareMany },
                onClick = { onAction(LibraryUiAction.OnShareManyClick) },
            )
            TopMenuItem(
                label = stringResource(CoreUiR.string.library_menu_create_pdf),
                disabledHint = stringResource(CoreUiR.string.library_menu_create_pdf_disabled).takeUnless { canCreatePdf },
                onClick = { onAction(LibraryUiAction.OnCreatePdfClick) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(CoreUiR.string.library_menu_settings)) },
                onClick = { onAction(LibraryUiAction.OnSettingsClick) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LibraryTopMenuPreview() {
    AppTheme { LibraryTopMenu(expanded = true, canShareMany = true, canCreatePdf = false, onAction = {}) }
}
