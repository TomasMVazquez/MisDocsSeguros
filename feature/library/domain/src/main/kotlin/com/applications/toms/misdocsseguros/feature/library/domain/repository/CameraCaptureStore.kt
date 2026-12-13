package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result

/** Private scratch files where the system camera writes a photo before it is imported. Every [uri] is one this store created. */
interface CameraCaptureStore {
    /** Creates an empty file for the camera to fill and returns its content URI. */
    suspend fun createTarget(): Result<String, DataError.Local>

    /** False when the camera left the file empty or the URI is not one of ours. */
    suspend fun hasContent(uri: String): Boolean

    /** Deletes the file behind [uri]; a URI that is not one of ours is ignored. */
    fun discard(uri: String)

    /** Deletes every capture file except [keepUri]. */
    suspend fun discardAllExcept(keepUri: String?)
}
