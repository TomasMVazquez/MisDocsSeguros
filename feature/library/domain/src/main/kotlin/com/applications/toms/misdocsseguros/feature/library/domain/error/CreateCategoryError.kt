package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface CreateCategoryError : Error {
    data object Blank : CreateCategoryError

    data object Duplicate : CreateCategoryError

    data class Storage(val error: DataError.Local) : CreateCategoryError
}
