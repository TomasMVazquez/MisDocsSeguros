package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class SelectableImageUi(
    val id: String,
    val name: String,
    /** Absolute path resolved by :data; null shows the generic document icon. */
    val thumbnailPath: String?,
    /** 1-based place in the PDF, null while not chosen. */
    val position: Int?,
)
