package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface ComposePdfError : Error {
    data object NoPages : ComposePdfError

    /** A page's image is missing or can't be decoded. */
    data object Unreadable : ComposePdfError

    data object OutOfMemory : ComposePdfError

    data class Storage(val error: DataError.Local) : ComposePdfError
}
