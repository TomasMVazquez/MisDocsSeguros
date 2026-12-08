package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityClick
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R

/** Only options that already work: «Import from files» arrives with HU-11 and «Scan» with INI-4. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDocumentSheet(
    onImportFromGallery: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            text = stringResource(R.string.library_add_sheet_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacing.large)
                .semantics { heading() },
        )
        val importFromGallery = stringResource(R.string.library_import_from_gallery)
        ListItem(
            headlineContent = { Text(text = importFromGallery) },
            leadingContent = { Icon(painter = painterResource(R.drawable.ic_photo), contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier
                .padding(bottom = MaterialTheme.spacing.medium)
                .accessibilityClick(label = importFromGallery, onClick = onImportFromGallery),
        )
    }
}
