package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection

import android.content.Context
import androidx.compose.material3.SnackbarHostState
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
fun rememberPdfSelectionState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    locale: Locale = LocalConfiguration.current.locales[0],
): PdfSelectionState = remember(scope, snackbarHostState, context, locale) {
    PdfSelectionState(scope, snackbarHostState, context, locale)
}

class PdfSelectionState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    private val locale: Locale,
) {
    fun pdfName(): String =
        context.getString(CoreUiR.string.document_default_pdf_name, formatDocumentDate(Clock.System.now(), locale))

    fun showError(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }
}
