package com.applications.toms.misdocsseguros.feature.library.domain.repository

interface DocumentFileLocator {
    /** Absolute path for a stored relative path, or null when it escapes the storage root. Pure path arithmetic, safe on the main thread. */
    fun localPathOf(relativePath: String): String?

    /** Deletes a plain copy made for a viewer (a decrypted PDF). Files outside that folder are left alone. */
    fun discardTemporary(localPath: String)
}
