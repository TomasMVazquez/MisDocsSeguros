package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.skeletonPainter
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.SelectableImageUi
import java.io.File
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun SelectableImageCell(
    image: SelectableImageUi,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val file = remember(image.thumbnailPath) { image.thumbnailPath?.let(::File) }
    val selected = image.position != null
    val state = if (image.position != null) {
        stringResource(CoreUiR.string.pdf_selection_state_selected, image.position)
    } else {
        stringResource(CoreUiR.string.pdf_selection_state_unselected)
    }
    val shape = MaterialTheme.shapes.medium
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MaterialTheme.sizes.selectionCellHeight)
            .clip(shape)
            .then(if (selected) Modifier.border(MaterialTheme.sizes.selectionBorder, MaterialTheme.colorScheme.primary, shape) else Modifier)
            .toggleable(value = selected, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics {
                contentDescription = image.name
                stateDescription = state
            },
    ) {
        AsyncImage(
            model = file,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = skeletonPainter(),
            error = painterResource(CoreUiR.drawable.ic_document),
            fallback = painterResource(CoreUiR.drawable.ic_document),
            modifier = Modifier.matchParentSize(),
        )
        if (image.position != null) {
            OrderBadge(
                position = image.position,
                modifier = Modifier.align(Alignment.TopEnd).padding(MaterialTheme.spacing.small),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SelectableImageCellPreview() {
    AppTheme {
        SelectableImageCell(
            image = SelectableImageUi("1", "DNI", thumbnailPath = null, position = 1),
            enabled = true,
            onToggle = {},
        )
    }
}
