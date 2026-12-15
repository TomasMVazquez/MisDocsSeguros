package com.applications.toms.misdocsseguros.core.ui

import com.applications.toms.misdocsseguros.core.domain.result.DataError

fun DataError.toUiText(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.StringResource(R.string.error_disk_full)
    DataError.Local.CORRUPTED -> UiText.StringResource(R.string.error_corrupted)
    DataError.Local.NOT_FOUND -> UiText.StringResource(R.string.error_not_found)
    DataError.Local.PERMISSION_DENIED -> UiText.StringResource(R.string.error_permission_denied)
    DataError.Local.UNKNOWN -> UiText.StringResource(R.string.error_generic)
}
