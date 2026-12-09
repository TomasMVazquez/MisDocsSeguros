package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi

@Composable
internal fun DocumentList(
    documents: List<DocumentCardUi>,
    onDocumentClick: (id: String) -> Unit,
    menuDocumentId: String?,
    onMoreClick: (id: String) -> Unit,
    onMenuDismiss: () -> Unit,
    onDeleteClick: (id: String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = MaterialTheme.spacing.medium,
            end = MaterialTheme.spacing.medium,
            // Room for the FAB so it never covers the last card.
            bottom = bottomPadding + MaterialTheme.sizes.fabClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
    ) {
        items(documents, key = { it.id }) { document ->
            DocumentCard(
                document,
                onClick = if (document.isViewable) {
                    { onDocumentClick(document.id) }
                } else {
                    null
                },
                isMenuOpen = menuDocumentId == document.id,
                onMoreClick = { onMoreClick(document.id) },
                onMenuDismiss = onMenuDismiss,
                onDeleteClick = { onDeleteClick(document.id) },
            )
        }
    }
}
