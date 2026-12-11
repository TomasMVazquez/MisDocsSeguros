package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.applications.toms.misdocsseguros.core.ui.device.DeviceAuthentication
import com.applications.toms.misdocsseguros.core.ui.device.LocalDeviceAuthentication

@Composable
fun rememberSettingsState(
    deviceAuthentication: DeviceAuthentication = LocalDeviceAuthentication.current,
): SettingsState = remember(deviceAuthentication) { SettingsState(deviceAuthentication) }

class SettingsState(private val deviceAuthentication: DeviceAuthentication) {
    val hasScreenLock: Boolean = deviceAuthentication.hasScreenLock()

    fun confirmDeviceUnlock(onResult: (Boolean) -> Unit) = deviceAuthentication.confirm(onResult)
}
