package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** «Document details» for the photo just picked; [sourceUri] is its content URI. */
@Serializable
data class DocumentDetailsKey(val sourceUri: String) : NavKey
