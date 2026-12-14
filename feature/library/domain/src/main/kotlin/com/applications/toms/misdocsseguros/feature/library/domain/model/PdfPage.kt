package com.applications.toms.misdocsseguros.feature.library.domain.model

/** The composer takes an ordered page list, so reordering or removing pages later only changes the list. */
sealed interface PdfPage {
    data class LibraryImage(val documentId: DocumentId) : PdfPage

    /** Content URI of an image outside the library (a scanned page). */
    data class File(val uri: String) : PdfPage
}
