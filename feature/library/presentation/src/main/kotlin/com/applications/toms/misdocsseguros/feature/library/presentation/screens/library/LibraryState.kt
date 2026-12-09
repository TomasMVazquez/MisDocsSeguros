package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.UiText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberLibraryState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
): LibraryState = remember(scope, snackbarHostState, context) { LibraryState(scope, snackbarHostState, context) }

class LibraryState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
) {
    fun showMessage(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }
}
