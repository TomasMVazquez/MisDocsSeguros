package com.applications.toms.misdocsseguros.feature.library.domain.model

/** One page of a PDF made by [com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer]; the page list is ordered, so reordering or removing pages later only changes the list. */
sealed interface PdfPage {
    data class LibraryImage(val documentId: DocumentId) : PdfPage

    /** Content URI of an image outside the library (a scanned page). */
    data class File(val uri: String) : PdfPage
}
