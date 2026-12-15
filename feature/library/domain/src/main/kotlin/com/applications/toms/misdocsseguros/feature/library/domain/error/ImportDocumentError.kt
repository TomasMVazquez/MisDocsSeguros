package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface ImportDocumentError : Error {
    data object EmptyName : ImportDocumentError

    data class Storage(val error: DataError.Local) : ImportDocumentError
}
