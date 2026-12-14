package com.applications.toms.misdocsseguros.feature.library.presentation.share

internal sealed class OnShareOptionsAction {
    data object OnAsIs : OnShareOptionsAction()
    data object OnWithWatermark : OnShareOptionsAction()
    data object OnDismiss : OnShareOptionsAction()
}
