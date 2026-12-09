package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DocumentCard(
    document: DocumentCardUi,
    onClick: (() -> Unit)?,
    isMenuOpen: Boolean,
    onMoreClick: () -> Unit,
    onMenuDismiss: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(document.createdAt, locale) { formatDocumentDate(document.createdAt, locale) }
    val file = remember(document.thumbnailPath) { document.thumbnailPath?.let(::File) }
    val openLabel = stringResource(R.string.document_card_open)
    val moreLabel = stringResource(R.string.document_card_more_options_action)
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(
                if (onClick != null) {
                    Modifier.combinedClickable(
                        role = Role.Button,
                        onClickLabel = openLabel,
                        onClick = onClick,
                        onLongClickLabel = moreLabel,
                        onLongClick = onMoreClick,
                    )
                } else {
                    // Cards that can't open yet (PDF until HU-19) still offer the menu on a long press.
                    Modifier
                        .pointerInput(onMoreClick) {
                            detectTapGestures(
                                onLongPress = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onMoreClick()
                                },
                            )
                        }
                        .semantics {
                            onLongClick(label = moreLabel) {
                                onMoreClick()
                                true
                            }
                        }
                },
            )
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
                contentDescription = stringResource(R.string.document_card_thumbnail_description, document.name),
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.ic_document),
                fallback = painterResource(R.drawable.ic_document),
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
                    text = stringResource(R.string.document_card_subtitle, document.categoryLabel.asString(), date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = onMoreClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = stringResource(R.string.document_card_more_options, document.name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DocumentMenu(expanded = isMenuOpen, onDismiss = onMenuDismiss, onDeleteClick = onDeleteClick)
            }
        }
    }
}
