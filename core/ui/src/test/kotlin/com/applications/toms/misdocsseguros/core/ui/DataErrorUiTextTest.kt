package com.applications.toms.misdocsseguros.core.ui

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import org.junit.Assert.assertEquals
import org.junit.Test

class DataErrorUiTextTest {

    @Test
    fun `every local error maps to its string resource`() {
        val expected = mapOf(
            DataError.Local.DISK_FULL to R.string.error_disk_full,
            DataError.Local.CORRUPTED to R.string.error_corrupted,
            DataError.Local.NOT_FOUND to R.string.error_not_found,
            DataError.Local.PERMISSION_DENIED to R.string.error_permission_denied,
            DataError.Local.UNKNOWN to R.string.error_generic,
        )
        DataError.Local.entries.forEach { error ->
            assertEquals(UiText.StringResource(expected.getValue(error)), error.toUiText())
        }
    }
}
