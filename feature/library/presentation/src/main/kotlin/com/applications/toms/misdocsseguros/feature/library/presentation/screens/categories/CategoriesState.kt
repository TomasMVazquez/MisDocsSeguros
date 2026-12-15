package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import android.content.Context
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberCategoriesState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    locale: Locale = LocalConfiguration.current.locales[0],
    listState: LazyListState = rememberLazyListState(),
    haptics: HapticFeedback = LocalHapticFeedback.current,
): CategoriesState = remember(scope, snackbarHostState, context, locale, listState, haptics) {
    CategoriesState(scope, snackbarHostState, context, CategoryDragState(listState, haptics))
}

class CategoriesState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    val dragState: CategoryDragState,
) {
    /** In the phone's language: a new name must not repeat what the user sees. */
    fun predefinedNames(): Map<PredefinedCategory, String> = PredefinedCategory.entries.associateWith { it.label().asString(context) }

    fun showMessage(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }
}
