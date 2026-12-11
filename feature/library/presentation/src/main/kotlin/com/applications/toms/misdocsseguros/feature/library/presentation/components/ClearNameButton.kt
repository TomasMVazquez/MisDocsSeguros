package com.applications.toms.misdocsseguros.feature.library.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.applications.toms.misdocsseguros.feature.library.presentation.R

@Composable
internal fun ClearNameButton(
    contentDescription: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = contentDescription,
        )
    }
}
