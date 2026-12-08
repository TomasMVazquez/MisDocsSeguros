package com.applications.toms.misdocsseguros.feature.library.domain.repository

/** Pure path arithmetic, no disk access, so it is safe on the main thread. */
interface DocumentFileLocator {
    /** Absolute path for a stored relative path, or null when it escapes the storage root. */
    fun localPathOf(relativePath: String): String?
}
