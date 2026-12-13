package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result

/** Private scratch files where the system camera writes a photo before it is imported. Every [uri] is one this store created. */
interface CameraCaptureStore {
    suspend fun createTarget(): Result<String, DataError.Local>

    /** False when the camera left the file empty or the URI is not one of ours. */
    suspend fun hasContent(uri: String): Boolean

    fun discard(uri: String)

    suspend fun discardAllExcept(keepUri: String?)
}
