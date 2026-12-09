package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface CreateCategoryError : Error {
    /** The name itself is the problem, so the user can fix it. */
    sealed interface Rejected : CreateCategoryError

    data object Blank : Rejected

    data object Duplicate : Rejected

    data class Storage(val error: DataError.Local) : CreateCategoryError
}
