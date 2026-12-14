package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components.CreatePdfBottomBar
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components.CreatingIndicator
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components.SelectableImageGrid
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.SelectableImageUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfSelectionContent(
    state: PdfSelectionUiState,
    onAction: (PdfSelectionUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(PdfSelectionUiAction.OnCancelClick) }, enabled = !state.isCreating) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_cancel),
                        )
                    }
                },
                title = {
                    val title = if (state.selectedCount > 0) {
                        stringResource(CoreUiR.string.pdf_selection_title_count, state.selectedCount)
                    } else {
                        stringResource(CoreUiR.string.pdf_selection_title)
                    }
                    Text(text = title, modifier = Modifier.semantics { heading() })
                },
            )
        },
        bottomBar = { CreatePdfBottomBar(enabled = state.canCreate, onAction = onAction) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            SelectableImageGrid(images = state.images, enabled = !state.isCreating, onAction = onAction)
            if (state.isCreating) {
                CreatingIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun PdfSelectionContentPreview() {
    AppTheme {
        PdfSelectionContent(
            state = PdfSelectionUiState(
                isLoading = false,
                images = listOf(
                    SelectableImageUi("1", "DNI", thumbnailPath = null, position = 2),
                    SelectableImageUi("2", "Pasaporte", thumbnailPath = null, position = 1),
                    SelectableImageUi("3", "Contrato de alquiler", thumbnailPath = null, position = null),
                ),
                selectedCount = 2,
            ),
            onAction = {},
        )
    }
}
