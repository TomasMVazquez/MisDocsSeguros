package com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberEditDocumentState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
): EditDocumentState = remember(scope, snackbarHostState, context) {
    EditDocumentState(scope, snackbarHostState, context)
}

class EditDocumentState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
) {
    fun showError(message: UiText, onRetry: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message.asString(context),
                actionLabel = context.getString(R.string.action_retry),
            )
            if (result == SnackbarResult.ActionPerformed) onRetry()
        }
    }
}
