package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.SelectableImageUi

private const val COLUMNS = 3

@Composable
internal fun SelectableImageGrid(
    images: List<SelectableImageUi>,
    enabled: Boolean,
    onAction: (PdfSelectionUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(COLUMNS),
        modifier = modifier,
        contentPadding = PaddingValues(MaterialTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        items(images, key = { it.id }) { image ->
            SelectableImageCell(
                image = image,
                enabled = enabled,
                onToggle = { onAction(PdfSelectionUiAction.OnImageClick(image.id)) },
            )
        }
    }
}
