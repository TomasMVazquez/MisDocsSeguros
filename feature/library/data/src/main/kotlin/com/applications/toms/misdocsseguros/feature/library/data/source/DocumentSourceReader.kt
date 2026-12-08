package com.applications.toms.misdocsseguros.feature.library.data.source

import java.io.InputStream

/** Reads what the user picked (a content URI); blocking calls, run them on the IO dispatcher. */
interface DocumentSourceReader {
    fun sizeInBytes(uri: String): Long?

    fun mimeType(uri: String): String?

    fun displayName(uri: String): String?

    fun open(uri: String): InputStream
}
