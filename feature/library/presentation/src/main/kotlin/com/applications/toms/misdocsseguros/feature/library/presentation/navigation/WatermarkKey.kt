package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The documents to share with a watermark, in the order they were chosen. */
@Serializable
data class WatermarkKey(val documentIds: List<String>) : NavKey
