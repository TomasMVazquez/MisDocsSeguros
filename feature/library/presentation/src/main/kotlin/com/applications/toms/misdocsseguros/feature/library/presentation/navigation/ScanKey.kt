package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Corner adjustment of a scan photo; [previousPages] are the pages already scanned, which «Pages» gets back with the new one. */
@Serializable
data class ScanKey(
    val photoUri: String,
    val suggestedName: String? = null,
    val categoryId: Long? = null,
    val previousPages: List<String> = emptyList(),
) : NavKey
