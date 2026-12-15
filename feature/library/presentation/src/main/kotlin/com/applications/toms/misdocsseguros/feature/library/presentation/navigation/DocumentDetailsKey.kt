package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * «Document details» for the file just picked; [sourceUri] is its content URI and [suggestedName]
 * its file name without extension (null for gallery photos, which get the default name).
 * [categoryId] comes from the library's active filter and is preselected (null keeps «Other»).
 */
@Serializable
data class DocumentDetailsKey(
    val sourceUri: String,
    val suggestedName: String? = null,
    val categoryId: Long? = null,
) : NavKey
