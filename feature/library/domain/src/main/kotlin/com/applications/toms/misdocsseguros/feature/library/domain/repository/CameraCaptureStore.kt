package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result

/** Private scratch files where the system camera writes a photo before it is imported. Every [uri] is one this store created. */
interface CameraCaptureStore {
    /** [suffix] is the file extension with its dot, because the FileProvider derives the MIME type from it. */
    suspend fun createTarget(suffix: String = JPEG_SUFFIX): Result<String, DataError.Local>

    /** False when the camera left the file empty or the URI is not one of ours. */
    suspend fun hasContent(uri: String): Boolean

    fun discard(uri: String)

    suspend fun discardAllExcept(keepUri: String?)
}

const val JPEG_SUFFIX = ".jpg"
const val PDF_SUFFIX = ".pdf"
