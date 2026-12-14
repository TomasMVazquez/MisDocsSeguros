package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector

class FakePerspectiveCorrector : PerspectiveCorrector {
    /** Pages whose correction fails; every other page comes back as `<imageUri>.corrected`. */
    val failures = mutableMapOf<String, ScanError>()
    val calls = mutableListOf<ScanPage>()

    override suspend fun correct(page: ScanPage): Result<String, ScanError> {
        calls += page
        return failures[page.imageUri]?.let { Result.Failure(it) } ?: Result.Success("${page.imageUri}.corrected")
    }
}
