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
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** Only options that already work: «Scan» arrives with INI-4. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddDocumentSheet(canTakePhoto: Boolean, onAction: (LibraryUiAction) -> Unit) {
    ModalBottomSheet(onDismissRequest = { onAction(LibraryUiAction.OnAddSheetDismiss) }) {
        Text(
            text = stringResource(CoreUiR.string.library_add_sheet_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacing.large)
                .semantics { heading() },
        )
        if (canTakePhoto) {
            AddDocumentOption(
                label = stringResource(CoreUiR.string.library_take_photo),
                iconRes = R.drawable.ic_camera,
                onClick = { onAction(LibraryUiAction.OnTakePhotoClick) },
            )
        }
        AddDocumentOption(
            label = stringResource(CoreUiR.string.library_import_from_gallery),
            iconRes = R.drawable.ic_photo,
            onClick = { onAction(LibraryUiAction.OnImportFromGalleryClick) },
        )
        AddDocumentOption(
            label = stringResource(CoreUiR.string.library_import_from_files),
            iconRes = R.drawable.ic_file,
            onClick = { onAction(LibraryUiAction.OnImportFromFilesClick) },
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.large),
        )
    }
}
