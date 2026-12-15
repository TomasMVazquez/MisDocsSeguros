package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface UpdateDocumentError : Error {
    data object EmptyName : UpdateDocumentError

    data class Storage(val error: DataError.Local) : UpdateDocumentError
}
