package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage

interface PerspectiveCorrector {
    /** Writes the area inside the page's quad, straightened into a rectangle and upright, as a new camera capture; the photo itself is left untouched. */
    suspend fun correct(page: ScanPage): Result<String, ScanError>
}
