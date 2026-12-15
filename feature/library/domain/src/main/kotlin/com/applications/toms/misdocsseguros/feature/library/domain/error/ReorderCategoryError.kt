package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface ReorderCategoryError : Error {
    data object NotFound : ReorderCategoryError

    data class Storage(val error: DataError.Local) : ReorderCategoryError
}
