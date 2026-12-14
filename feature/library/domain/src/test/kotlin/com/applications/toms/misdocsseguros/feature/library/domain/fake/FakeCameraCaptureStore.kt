package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore

class FakeCameraCaptureStore : CameraCaptureStore {
    var createResult: Result<String, DataError.Local> = Result.Success("content://captures/photo.jpg")
    var contentByUri = mutableMapOf<String, Boolean>()
    val discarded = mutableListOf<String>()
    val sweptKeeping = mutableListOf<String?>()

    override suspend fun createTarget(suffix: String): Result<String, DataError.Local> = createResult

    override suspend fun hasContent(uri: String): Boolean = contentByUri[uri] ?: false

    override fun discard(uri: String) {
        discarded += uri
    }

    override suspend fun discardAllExcept(keepUri: String?) {
        sweptKeeping += keepUri
    }
}
