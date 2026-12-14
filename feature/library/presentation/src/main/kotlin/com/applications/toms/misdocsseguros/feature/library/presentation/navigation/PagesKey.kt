package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The scanned pages so far, as straightened images in capture order; [suggestedName] and [categoryId] travel on to «Document details» unchanged. */
@Serializable
data class PagesKey(
    val pageUris: List<String>,
    val suggestedName: String? = null,
    val categoryId: Long? = null,
) : NavKey
