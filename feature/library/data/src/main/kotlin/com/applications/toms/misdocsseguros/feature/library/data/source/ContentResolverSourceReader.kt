package com.applications.toms.misdocsseguros.feature.library.data.source

import android.content.ContentResolver
import android.provider.OpenableColumns
import android.net.Uri
import java.io.FileNotFoundException
import java.io.InputStream

class ContentResolverSourceReader(private val contentResolver: ContentResolver) : DocumentSourceReader {

    override fun sizeInBytes(uri: String): Long? =
        contentResolver.query(Uri.parse(uri), arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (column >= 0 && cursor.moveToFirst() && !cursor.isNull(column)) cursor.getLong(column) else null
        }

    override fun mimeType(uri: String): String? = contentResolver.getType(Uri.parse(uri))

    override fun displayName(uri: String): String? =
        contentResolver.query(Uri.parse(uri), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (column >= 0 && cursor.moveToFirst() && !cursor.isNull(column)) cursor.getString(column) else null
        }

    override fun open(uri: String): InputStream =
        contentResolver.openInputStream(Uri.parse(uri)) ?: throw FileNotFoundException()
}
