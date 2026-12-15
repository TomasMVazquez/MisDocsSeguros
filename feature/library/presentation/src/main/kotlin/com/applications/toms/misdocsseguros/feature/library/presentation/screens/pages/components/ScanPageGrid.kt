package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.ScanPageUi

private const val COLUMNS = 2

@Composable
internal fun ScanPageGrid(pages: List<ScanPageUi>, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(COLUMNS),
        modifier = modifier,
        contentPadding = PaddingValues(MaterialTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
    ) {
        items(pages, key = { it.id }) { page ->
            ScanPageItem(page = page, totalPages = pages.size)
        }
    }
}
