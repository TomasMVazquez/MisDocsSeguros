package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.components.DocumentDetailsForm
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.components.SavingIndicator
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.CategoryChipUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailsContent(
    state: DocumentDetailsUiState,
    onAction: (DocumentDetailsUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(DocumentDetailsUiAction.OnCloseClick) }, enabled = !state.isSaving) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(CoreUiR.string.document_details_close),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(if (state.isEditing) CoreUiR.string.edit_document_title else CoreUiR.string.document_details_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
            )
        },
    ) { innerPadding ->
        if (state.isSaving) {
            SavingIndicator(modifier = Modifier.padding(innerPadding))
        } else {
            DocumentDetailsForm(state = state, onAction = onAction, modifier = Modifier.padding(innerPadding))
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DocumentDetailsContentPreview() {
    AppTheme {
        DocumentDetailsContent(
            state = DocumentDetailsUiState(
                sourceUri = "",
                name = "DNI",
                categories = listOf(
                    CategoryChipUi(1, UiText.StringResource(CoreUiR.string.category_identity)),
                    CategoryChipUi(5, UiText.StringResource(CoreUiR.string.category_other)),
                ),
                selectedCategoryId = 1,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun DocumentDetailsContentErrorPreview() {
    AppTheme {
        DocumentDetailsContent(
            state = DocumentDetailsUiState(
                sourceUri = "",
                name = "",
                nameError = UiText.StringResource(CoreUiR.string.document_name_required),
                selectedCategoryId = 5,
            ),
            onAction = {},
        )
    }
}
