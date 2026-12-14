package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun DocumentMenu(documentId: String, expanded: Boolean, onAction: (LibraryUiAction) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = { onAction(LibraryUiAction.OnDocumentMenuDismiss) }) {
        DropdownMenuItem(
            text = { Text(stringResource(CoreUiR.string.document_menu_edit)) },
            onClick = { onAction(LibraryUiAction.OnEditDocumentClick(documentId)) },
            leadingIcon = { Icon(painterResource(CoreUiR.drawable.ic_edit), contentDescription = null) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(CoreUiR.string.library_share)) },
            onClick = { onAction(LibraryUiAction.OnShareDocumentClick(documentId)) },
            leadingIcon = { Icon(painterResource(CoreUiR.drawable.ic_share), contentDescription = null) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(CoreUiR.string.document_menu_delete)) },
            onClick = { onAction(LibraryUiAction.OnDeleteDocumentClick(documentId)) },
            leadingIcon = { Icon(painterResource(CoreUiR.drawable.ic_delete), contentDescription = null) },
            colors = MenuDefaults.itemColors(
                textColor = MaterialTheme.colorScheme.error,
                leadingIconColor = MaterialTheme.colorScheme.error,
            ),
        )
    }
}

@PreviewLightDark
@Composable
private fun DocumentMenuPreview() {
    AppTheme { DocumentMenu(documentId = "a", expanded = true, onAction = {}) }
}
