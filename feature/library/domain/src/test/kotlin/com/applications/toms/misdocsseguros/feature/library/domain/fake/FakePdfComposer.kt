package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer

class FakePdfComposer : PdfComposer {
    var result: Result<String, ComposePdfError> = Result.Success("content://captures/pdf.pdf")
    val calls = mutableListOf<List<PdfPage>>()

    override suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError> {
        calls += pages
        return result
    }
}
