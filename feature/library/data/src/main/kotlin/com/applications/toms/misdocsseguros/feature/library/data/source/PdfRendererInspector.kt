package com.applications.toms.misdocsseguros.feature.library.data.source

import android.content.ContentResolver
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import java.io.FileNotFoundException
import java.io.IOException

class PdfRendererInspector(private val contentResolver: ContentResolver) : PdfInspector {

    override fun isReadable(uri: String): Boolean {
        val descriptor = contentResolver.openFileDescriptor(Uri.parse(uri), "r") ?: throw FileNotFoundException()
        // PdfRenderer owns the descriptor once created; if creation fails it has to be closed here.
        return try {
            PdfRenderer(descriptor).use { renderer -> renderer.pageCount > 0 }
        } catch (e: SecurityException) {
            // Password-protected PDF.
            descriptor.close()
            false
        } catch (e: IOException) {
            // Damaged or not really a PDF.
            descriptor.close()
            false
        }
    }
}
