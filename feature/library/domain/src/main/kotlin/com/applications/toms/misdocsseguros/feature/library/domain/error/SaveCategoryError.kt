package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface SaveCategoryError : Error {
    /** The name itself is the problem, so the user can fix it. */
    sealed interface Rejected : SaveCategoryError

    data object Blank : Rejected

    data object Duplicate : Rejected

    /** Only when renaming: the category is gone or is a predefined one. */
    data object NotFound : SaveCategoryError

    data class Storage(val error: DataError.Local) : SaveCategoryError
}
