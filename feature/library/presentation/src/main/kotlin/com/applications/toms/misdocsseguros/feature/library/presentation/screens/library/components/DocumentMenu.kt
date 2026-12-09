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
import com.applications.toms.misdocsseguros.feature.library.presentation.R

/** Only «Eliminar» until «Editar» arrives with HU-14 (HU-2 rule: nothing without a function). */
@Composable
internal fun DocumentMenu(expanded: Boolean, onDismiss: () -> Unit, onDeleteClick: () -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.document_menu_delete)) },
            onClick = onDeleteClick,
            leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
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
    AppTheme { DocumentMenu(expanded = true, onDismiss = {}, onDeleteClick = {}) }
}
