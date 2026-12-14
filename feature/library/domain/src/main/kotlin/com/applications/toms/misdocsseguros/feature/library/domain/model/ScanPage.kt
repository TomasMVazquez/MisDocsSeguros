package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A photo of a document and where its four corners are. */
data class ScanPage(val imageUri: String, val quad: Quad)
