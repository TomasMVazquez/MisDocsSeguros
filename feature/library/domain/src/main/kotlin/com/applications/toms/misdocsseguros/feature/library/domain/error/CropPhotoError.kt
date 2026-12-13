package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface CropPhotoError : Error {
    data object Unreadable : CropPhotoError

    data object OutOfMemory : CropPhotoError

    data class Storage(val error: DataError.Local) : CropPhotoError
}
