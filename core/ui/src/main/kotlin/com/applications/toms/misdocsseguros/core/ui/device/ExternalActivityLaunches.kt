package com.applications.toms.misdocsseguros.core.ui.device

import androidx.compose.runtime.staticCompositionLocalOf

fun interface ExternalActivityLaunches {
    fun beforeLaunch()
}

val LocalExternalActivityLaunches = staticCompositionLocalOf<ExternalActivityLaunches> {
    ExternalActivityLaunches {}
}
