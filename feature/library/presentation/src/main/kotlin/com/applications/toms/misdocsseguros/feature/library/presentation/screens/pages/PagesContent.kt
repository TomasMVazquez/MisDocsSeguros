package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages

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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components.DiscardScanDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components.PagesBottomBar
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components.ScanPageGrid
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.ScanPageUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components.CreatingIndicator
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagesContent(
    state: PagesUiState,
    onAction: (PagesUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(PagesUiAction.OnBackClick) }, enabled = !state.isWorking) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_cancel),
                        )
                    }
                },
                title = {
                    // The count is announced when it changes, which is how the user hears that a page was added.
                    Text(
                        text = stringResource(CoreUiR.string.scan_pages_title_count, state.pages.size),
                        modifier = Modifier.semantics {
                            heading()
                            liveRegion = LiveRegionMode.Polite
                        },
                    )
                },
            )
        },
        bottomBar = { PagesBottomBar(enabled = !state.isWorking, onAction = onAction) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            ScanPageGrid(pages = state.pages)
            if (state.isWorking) {
                CreatingIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
    if (state.isDiscardDialogVisible) {
        DiscardScanDialog(
            pageCount = state.pages.size,
            onConfirm = { onAction(PagesUiAction.OnDiscardConfirm) },
            onDismiss = { onAction(PagesUiAction.OnDiscardDismiss) },
        )
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun PagesContentPreview() {
    AppTheme {
        PagesContent(
            state = PagesUiState(pages = listOf(ScanPageUi("1", "", 1), ScanPageUi("2", "", 2), ScanPageUi("3", "", 3))),
            onAction = {},
        )
    }
}
