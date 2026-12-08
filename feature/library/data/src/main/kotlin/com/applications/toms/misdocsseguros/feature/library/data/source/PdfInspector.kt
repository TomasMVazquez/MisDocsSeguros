package com.applications.toms.misdocsseguros.feature.library.data.source

/**
 * Tells whether a PDF can be shown. Returns false for password-protected or damaged files;
 * failures to reach the file at all (lost permission, missing file) are thrown instead.
 */
fun interface PdfInspector {
    fun isReadable(uri: String): Boolean
}
