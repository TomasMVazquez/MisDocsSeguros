package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.presentation.R

@Composable
internal fun CategoryDragHandle(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clearAndSetSemantics {}
            .size(MaterialTheme.sizes.categoryIconCell),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_drag_handle),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryDragHandlePreview() {
    AppTheme { CategoryDragHandle() }
}
