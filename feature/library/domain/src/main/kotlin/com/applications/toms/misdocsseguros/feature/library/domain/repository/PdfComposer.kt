package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage

interface PdfComposer {
    /** One A4 page per entry, in list order, as a plain PDF in the camera scratch folder; nothing is left behind on failure. */
    suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError>
}
