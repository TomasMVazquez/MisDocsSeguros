package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import java.util.Locale
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
fun rememberDocumentDetailsState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    locale: Locale = LocalConfiguration.current.locales[0],
): DocumentDetailsState = remember(scope, snackbarHostState, context, locale) {
    DocumentDetailsState(scope, snackbarHostState, context, locale)
}

class DocumentDetailsState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    private val locale: Locale,
) {
    /** The default name needs string resources and today's date, so the screen provides it. */
    fun defaultName(): String =
        context.getString(CoreUiR.string.document_default_name, formatDocumentDate(Clock.System.now(), locale))

    fun showError(message: UiText, onRetry: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message.asString(context),
                actionLabel = context.getString(CoreUiR.string.action_retry),
            )
            if (result == SnackbarResult.ActionPerformed) onRetry()
        }
    }
}
