package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberDocumentDetailsState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
): DocumentDetailsState = remember(scope, snackbarHostState) { DocumentDetailsState(scope, snackbarHostState) }

class DocumentDetailsState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
) {
    fun showError(message: String, retryLabel: String, onRetry: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(message = message, actionLabel = retryLabel)
            if (result == SnackbarResult.ActionPerformed) onRetry()
        }
    }
}
