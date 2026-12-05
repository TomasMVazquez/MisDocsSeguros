package com.applications.toms.misdocsseguros.core.domain.result

/**
 * Only local errors: the MVP has no network layer (ADR-0002).
 * INI-8 adds `Network` together with its own ADR.
 */
sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        CORRUPTED,
        NOT_FOUND,
        PERMISSION_DENIED,
        UNKNOWN,
    }
}
