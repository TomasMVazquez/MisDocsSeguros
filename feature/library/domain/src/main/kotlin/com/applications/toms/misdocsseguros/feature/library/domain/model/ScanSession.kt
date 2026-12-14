package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A photo of a document and where its four corners are. */
data class ScanPage(val imageUri: String, val quad: Quad)

/** The pages scanned so far, in the order they will have in the PDF. */
data class ScanSession(val pages: List<ScanPage> = emptyList()) {
    fun append(page: ScanPage): ScanSession = copy(pages = pages + page)
}
