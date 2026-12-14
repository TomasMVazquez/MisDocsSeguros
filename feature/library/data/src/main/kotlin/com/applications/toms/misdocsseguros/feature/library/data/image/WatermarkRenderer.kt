package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import java.io.File

/** The Android drawing apart, so the store's folders and cleanup run in plain JVM tests. */
interface WatermarkRenderer {
    /** Writes to [target] a copy of the plain [source] with [watermark] on every page. Blocking: call it off the main thread. */
    fun render(type: DocumentType, source: File, watermark: Watermark, target: File): Result<Unit, DataError.Local>
}
