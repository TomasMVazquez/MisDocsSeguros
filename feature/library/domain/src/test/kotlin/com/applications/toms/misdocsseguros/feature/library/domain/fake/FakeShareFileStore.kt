package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore

class FakeShareFileStore : ShareFileStore {
    val prepared = mutableListOf<Pair<Document, String>>()
    var failOn: String? = null
    var clearCalls = 0

    override suspend fun prepare(document: Document, fileName: String): Result<String, DataError.Local> {
        if (document.id.value == failOn) return Result.Failure(DataError.Local.DISK_FULL)
        prepared += document to fileName
        return Result.Success("content://share/$fileName")
    }

    val watermarked = mutableListOf<Triple<Document, String, Watermark>>()

    override suspend fun prepareWatermarked(document: Document, fileName: String, watermark: Watermark): Result<String, DataError.Local> {
        if (document.id.value == failOn) return Result.Failure(DataError.Local.DISK_FULL)
        watermarked += Triple(document, fileName, watermark)
        return Result.Success("content://share/marked/$fileName")
    }

    override suspend fun clearAll() {
        clearCalls++
        prepared.clear()
        watermarked.clear()
    }
}
