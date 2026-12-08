package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityClick
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R

/** Only options that already work: «Scan» arrives with INI-4. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDocumentSheet(
    onImportFromGallery: () -> Unit,
    onImportFromFiles: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.library_add_sheet_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacing.large)
                .semantics { heading() },
        )
        AddOption(
            label = stringResource(R.string.library_import_from_gallery),
            iconRes = R.drawable.ic_photo,
            onClick = onImportFromGallery,
        )
        AddOption(
            label = stringResource(R.string.library_import_from_files),
            iconRes = R.drawable.ic_file,
            onClick = onImportFromFiles,
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.large),
        )
    }
}

@Composable
private fun AddOption(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .accessibilityClick(label = label, onClick = onClick)
            .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
