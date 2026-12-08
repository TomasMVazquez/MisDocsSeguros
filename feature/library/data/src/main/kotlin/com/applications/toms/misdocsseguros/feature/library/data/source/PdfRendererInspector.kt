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
        val renderer = try {
            PdfRenderer(descriptor)
        } catch (e: SecurityException) {
            // Password-protected PDF.
            descriptor.close()
            return false
        } catch (e: IOException) {
            // Damaged or not really a PDF.
            descriptor.close()
            return false
        } catch (e: IllegalArgumentException) {
            // Some cloud providers hand out a pipe, which PdfRenderer can't seek: it can't be checked
            // here, so it is accepted; the thumbnail renders from Coil's copy or falls back to the icon.
            descriptor.close()
            return true
        }
        return renderer.use { it.pageCount > 0 }
    }
}
