package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
internal fun TopMenuItem(label: String, disabledHint: String?, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Column {
                Text(label)
                if (disabledHint != null) {
                    Text(text = disabledHint, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        enabled = disabledHint == null,
        onClick = onClick,
    )
}
