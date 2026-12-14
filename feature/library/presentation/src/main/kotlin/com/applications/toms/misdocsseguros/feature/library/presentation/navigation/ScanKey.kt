package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Corner adjustment of a scan photo before «Document details»; [suggestedName] and [categoryId] travel on to it unchanged. */
@Serializable
data class ScanKey(
    val photoUri: String,
    val suggestedName: String? = null,
    val categoryId: Long? = null,
) : NavKey
