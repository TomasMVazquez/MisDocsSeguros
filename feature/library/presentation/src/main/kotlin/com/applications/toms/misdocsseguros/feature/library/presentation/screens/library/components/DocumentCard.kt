package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.skeletonPainter
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import java.io.File
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DocumentCard(
    document: DocumentCardUi,
    isMenuOpen: Boolean,
    onAction: (LibraryUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(document.createdAt, locale) { formatDocumentDate(document.createdAt, locale) }
    val file = remember(document.thumbnailPath) { document.thumbnailPath?.let(::File) }
    val openLabel = stringResource(CoreUiR.string.document_card_open)
    val moreLabel = stringResource(CoreUiR.string.document_card_more_options_action)
    val onMoreClick = { onAction(LibraryUiAction.OnDocumentMenuClick(document.id)) }
    val isMarked = document.isSelected == true
    val markedState = stringResource(
        if (isMarked) CoreUiR.string.library_selection_state_selected else CoreUiR.string.library_selection_state_unselected,
    )
    val interaction = if (document.isSelected != null) {
        Modifier
            .toggleable(value = isMarked, role = Role.Checkbox, onValueChange = { onAction(LibraryUiAction.OnDocumentClick(document.id)) })
            .semantics { stateDescription = markedState }
    } else {
        Modifier.combinedClickable(
            role = Role.Button,
            onClickLabel = openLabel,
            onClick = { onAction(LibraryUiAction.OnDocumentClick(document.id)) },
            onLongClickLabel = moreLabel,
            onLongClick = onMoreClick,
        )
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(interaction)
            .accessibilityBlock(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.mediumSmall),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = file,
                imageLoader = currentDocumentImageLoader(),
                contentDescription = stringResource(CoreUiR.string.document_card_thumbnail_description, document.name),
                contentScale = ContentScale.Crop,
                placeholder = skeletonPainter(),
                error = painterResource(CoreUiR.drawable.ic_document),
                fallback = painterResource(CoreUiR.drawable.ic_document),
                modifier = Modifier
                    .size(width = MaterialTheme.sizes.documentThumbnailWidth, height = MaterialTheme.sizes.documentThumbnailHeight)
                    .clip(MaterialTheme.shapes.small),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(CoreUiR.string.document_card_subtitle, document.categoryLabel.asString(), date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (document.isSelected != null) {
                Checkbox(checked = isMarked, onCheckedChange = null)
            } else {
                Box {
                    IconButton(onClick = onMoreClick) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_more_vert),
                            contentDescription = stringResource(CoreUiR.string.document_card_more_options, document.name),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DocumentMenu(documentId = document.id, expanded = isMenuOpen, onAction = onAction)
                }
            }
        }
    }
}
