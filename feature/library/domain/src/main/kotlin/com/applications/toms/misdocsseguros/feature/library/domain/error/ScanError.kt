package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface ScanError : Error {
    data object Unreadable : ScanError

    data object OutOfMemory : ScanError

    data class Storage(val error: DataError.Local) : ScanError
}
