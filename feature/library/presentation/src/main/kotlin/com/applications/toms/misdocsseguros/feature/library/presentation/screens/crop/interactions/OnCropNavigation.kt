package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions

sealed class OnCropNavigation {
    data class OnOpenDetails(val photoUri: String) : OnCropNavigation()
    data object OnBack : OnCropNavigation()
}
