package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.OnDocumentDetailsNavigation
import kotlin.time.Clock
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentDetailsScreen(
    sourceUri: String,
    suggestedName: String?,
    onNavigation: (OnDocumentDetailsNavigation) -> Unit,
    screenState: DocumentDetailsState = rememberDocumentDetailsState(),
    viewModel: DocumentDetailsViewModel = koinViewModel { parametersOf(sourceUri) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val retryLabel = stringResource(R.string.action_retry)

    // The default name needs string resources and today's date, so the screen provides it once.
    val locale = LocalConfiguration.current.locales[0]
    val defaultName = stringResource(R.string.document_default_name, formatDocumentDate(Clock.System.now(), locale))
    LaunchedEffect(Unit) { viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested(suggestedName ?: defaultName)) }

    // Leaving mid-save would cancel the copy; system back is held like the Close button until it ends.
    BackHandler(enabled = state.isSaving) {}

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentDetailsUiEffect.NavigateBack -> onNavigation(OnDocumentDetailsNavigation.OnBack)
            is DocumentDetailsUiEffect.ShowError -> screenState.showError(
                message = effect.message.asString(context),
                retryLabel = retryLabel,
                onRetry = { viewModel.onAction(DocumentDetailsUiAction.OnSaveClick) },
            )
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentDetailsContent(state = state, onAction = viewModel::onAction, snackbarHostState = screenState.snackbarHostState)
    }
}
