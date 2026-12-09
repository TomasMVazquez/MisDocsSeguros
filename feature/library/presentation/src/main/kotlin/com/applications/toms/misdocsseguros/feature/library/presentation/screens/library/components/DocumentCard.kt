package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityClick
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import java.io.File

@Composable
internal fun DocumentCard(document: DocumentCardUi, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(document.createdAt, locale) { formatDocumentDate(document.createdAt, locale) }
    val file = remember(document.thumbnailPath) { document.thumbnailPath?.let(::File) }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(
                if (onClick != null) {
                    Modifier.accessibilityClick(label = stringResource(R.string.document_card_open), onClick = onClick)
                } else {
                    Modifier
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
        }
    }
}
