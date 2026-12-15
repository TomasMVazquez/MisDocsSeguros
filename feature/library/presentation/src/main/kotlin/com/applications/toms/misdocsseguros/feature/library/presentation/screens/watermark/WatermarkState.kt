package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.presentation.share.startShareChooser
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberWatermarkState(
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    locale: Locale = LocalConfiguration.current.locales[0],
    scope: CoroutineScope = rememberCoroutineScope(),
): WatermarkState = remember(snackbarHostState, context, locale, scope) { WatermarkState(snackbarHostState, context, locale, scope) }

class WatermarkState(
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    private val locale: Locale,
    private val scope: CoroutineScope,
) {
    val todayLabel: String = watermarkDateLabel(LocalDate.now(), locale)

    fun share(files: List<ShareFile>) = context.startShareChooser(files)

    fun showMessage(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }
}
