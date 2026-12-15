package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.applications.toms.misdocsseguros.core.ui.device.DeviceAuthentication
import com.applications.toms.misdocsseguros.core.ui.device.LocalDeviceAuthentication

@Composable
fun rememberWelcomeState(
    deviceAuthentication: DeviceAuthentication = LocalDeviceAuthentication.current,
): WelcomeState = remember(deviceAuthentication) { WelcomeState(deviceAuthentication.hasScreenLock()) }

class WelcomeState(val hasScreenLock: Boolean)
