package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R

/** Only options that already work: «Scan» arrives with INI-4. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddDocumentSheet(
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
        AddDocumentOption(
            label = stringResource(R.string.library_import_from_gallery),
            iconRes = R.drawable.ic_photo,
            onClick = onImportFromGallery,
        )
        AddDocumentOption(
            label = stringResource(R.string.library_import_from_files),
            iconRes = R.drawable.ic_file,
            onClick = onImportFromFiles,
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.large),
        )
    }
}
