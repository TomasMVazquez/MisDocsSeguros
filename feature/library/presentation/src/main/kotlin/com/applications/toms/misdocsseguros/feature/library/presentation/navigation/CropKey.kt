package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Crop of a camera photo before «Document details»; [suggestedName] and [categoryId] travel on to it unchanged. */
@Serializable
data class CropKey(
    val photoUri: String,
    val suggestedName: String? = null,
    val categoryId: Long? = null,
) : NavKey
