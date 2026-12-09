package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberLibraryState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
): LibraryState = remember(scope, snackbarHostState) { LibraryState(scope, snackbarHostState) }

class LibraryState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
) {
    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }
}
