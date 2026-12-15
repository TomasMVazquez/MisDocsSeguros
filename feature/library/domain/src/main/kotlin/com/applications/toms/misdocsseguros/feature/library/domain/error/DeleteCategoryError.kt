package com.applications.toms.misdocsseguros.feature.library.domain.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Error

sealed interface DeleteCategoryError : Error {
    data object NotFound : DeleteCategoryError

    data object LastCategory : DeleteCategoryError

    data object OthersHasDocuments : DeleteCategoryError

    data class Storage(val error: DataError.Local) : DeleteCategoryError
}
