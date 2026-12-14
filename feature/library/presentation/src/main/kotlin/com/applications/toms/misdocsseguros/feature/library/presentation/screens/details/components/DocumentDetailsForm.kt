package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.skeletonPainter
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.components.ClearNameButton
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DocumentDetailsForm(
    state: DocumentDetailsUiState,
    onAction: (DocumentDetailsUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        AsyncImage(
            model = state.sourceUri,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = stringResource(CoreUiR.string.document_details_preview_description),
            contentScale = ContentScale.Fit,
            placeholder = skeletonPainter(),
            error = painterResource(CoreUiR.drawable.ic_document),
            modifier = Modifier
                .fillMaxWidth()
                .height(MaterialTheme.sizes.documentPreviewHeight)
                .clip(MaterialTheme.shapes.medium),
        )
        val nameError = state.nameError
        val nameFocusRequester = remember { FocusRequester() }
        OutlinedTextField(
            value = state.name.orEmpty(),
            onValueChange = { onAction(DocumentDetailsUiAction.OnNameChange(it)) },
            label = { Text(text = stringResource(CoreUiR.string.document_details_name)) },
            isError = nameError != null,
            supportingText = if (nameError != null) {
                { Text(text = nameError.asString()) }
            } else {
                null
            },
            trailingIcon = if (state.canClearName) {
                {
                    ClearNameButton(
                        contentDescription = stringResource(CoreUiR.string.document_details_name_clear),
                        onClick = {
                            onAction(DocumentDetailsUiAction.OnNameChange(""))
                            nameFocusRequester.requestFocus()
                        },
                    )
                }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester),
        )
        Text(
            text = stringResource(CoreUiR.string.document_details_category),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            // Groups the chips so TalkBack announces the position, e.g. "1 of 5".
            modifier = Modifier.selectableGroup(),
        ) {
            state.categories.forEach { category ->
                FilterChip(
                    selected = category.id == state.selectedCategoryId,
                    onClick = { onAction(DocumentDetailsUiAction.OnCategoryClick(category.id)) },
                    label = { Text(text = category.label.asString()) },
                    // Only one category per document: TalkBack announces them as radio buttons.
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
        ) {
            TextButton(onClick = { onAction(DocumentDetailsUiAction.OnCloseClick) }) {
                Text(text = stringResource(CoreUiR.string.document_details_cancel))
            }
            Button(onClick = { onAction(DocumentDetailsUiAction.OnSaveClick) }, enabled = state.canSave) {
                Text(text = stringResource(CoreUiR.string.document_details_save))
            }
        }
    }
}
