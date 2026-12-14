package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document

/** Decrypted copies in private cache that other apps may read until they are cleared. */
interface ShareFileStore {
    /** Returns the content URI of a plain copy of [document] named [fileName]. */
    suspend fun prepare(document: Document, fileName: String): Result<String, DataError.Local>

    suspend fun clearAll()
}
