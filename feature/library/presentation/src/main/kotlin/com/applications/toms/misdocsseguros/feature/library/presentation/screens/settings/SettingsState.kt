package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.applications.toms.misdocsseguros.core.ui.device.DeviceAuthentication
import com.applications.toms.misdocsseguros.core.ui.device.LocalDeviceAuthentication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
fun rememberSettingsState(
    deviceAuthentication: DeviceAuthentication = LocalDeviceAuthentication.current,
    context: Context = LocalContext.current,
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
): SettingsState = remember(deviceAuthentication, context, scope, snackbarHostState) {
    SettingsState(deviceAuthentication, context, scope, snackbarHostState)
}

class SettingsState(
    private val deviceAuthentication: DeviceAuthentication,
    private val context: Context,
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
) {
    val hasScreenLock: Boolean = deviceAuthentication.hasScreenLock()

    fun confirmDeviceUnlock(onResult: (Boolean) -> Unit) = deviceAuthentication.confirm(onResult)

    fun openPrivacyPolicy() = openLink(CoreUiR.string.legal_privacy_url, CoreUiR.string.settings_privacy_policy_error)

    fun openTermsOfUse() = openLink(CoreUiR.string.legal_terms_url, CoreUiR.string.settings_terms_of_use_error)

    private fun openLink(@StringRes url: Int, @StringRes error: Int) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(url))))
        } catch (e: ActivityNotFoundException) {
            scope.launch { snackbarHostState.showSnackbar(context.getString(error)) }
        }
    }
}
