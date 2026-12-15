package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface InspectSourceError : Error {
    /** Password-protected or damaged: it can't be shown, so it is not imported. */
    data object UnreadablePdf : InspectSourceError

    data class Storage(val error: DataError.Local) : InspectSourceError
}
