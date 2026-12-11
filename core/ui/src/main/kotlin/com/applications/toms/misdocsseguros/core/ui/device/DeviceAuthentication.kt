package com.applications.toms.misdocsseguros.core.ui.device

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Asks the phone's own unlock (fingerprint or screen lock) from any screen. The activity provides it,
 * because only an activity can show the system prompt.
 */
interface DeviceAuthentication {
    /** True when the phone has a screen lock (PIN, pattern or password). */
    fun hasScreenLock(): Boolean

    /** Shows the system prompt; [onResult] gets true only when the user passes it. */
    fun confirm(onResult: (Boolean) -> Unit)
}

val LocalDeviceAuthentication = staticCompositionLocalOf<DeviceAuthentication> {
    error("DeviceAuthentication is provided by the activity")
}
