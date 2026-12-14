package com.applications.toms.misdocsseguros.feature.library.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.net.Uri
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPageLayout
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PDF_SUFFIX
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.withContext

/** Pages are decoded one at a time and recycled, so memory holds a single image however long the list is. */
class PdfDocumentComposer(
    private val documentDao: DocumentDao,
    private val fileStorage: FileStorage,
    private val contentResolver: ContentResolver,
    private val store: CameraCaptureStore,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : PdfComposer {

    override suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError> = withContext(dispatchers.io) {
        if (pages.isEmpty()) return@withContext Result.Failure(ComposePdfError.NoPages)
        val target = when (val created = store.createTarget(PDF_SUFFIX)) {
            is Result.Success -> created.data
            is Result.Failure -> return@withContext Result.Failure(ComposePdfError.Storage(created.error))
        }
        val written = try {
            writePdf(pages, target)
        } catch (e: OutOfMemoryError) {
            Result.Failure(ComposePdfError.OutOfMemory)
        }
        when (written) {
            is Result.Success -> Result.Success(target)
            is Result.Failure -> {
                store.discard(target)
                written
            }
        }
    }

    private suspend fun writePdf(pages: List<PdfPage>, targetUri: String): Result<Unit, ComposePdfError> {
        val pdf = PdfDocument()
        try {
            pages.forEachIndexed { index, page ->
                val bytes = when (val read = readBytes(page)) {
                    is Result.Success -> read.data ?: return Result.Failure(ComposePdfError.Unreadable)
                    is Result.Failure -> return Result.Failure(ComposePdfError.Storage(read.error))
                }
                val bitmap = decodeUpright(bytes) ?: return Result.Failure(ComposePdfError.Unreadable)
                try {
                    drawPage(pdf, pageNumber = index + 1, bitmap = bitmap)
                } finally {
                    bitmap.recycle()
                }
            }
            val written = safeLocalCall(errorReporter) {
                val output = contentResolver.openOutputStream(Uri.parse(targetUri), "wt") ?: throw IOException("No output stream")
                output.use { pdf.writeTo(it) }
            }
            return when (written) {
                is Result.Success -> Result.Success(Unit)
                is Result.Failure -> Result.Failure(ComposePdfError.Storage(written.error))
            }
        } finally {
            pdf.close()
        }
    }

    /** Null data means the page's image no longer exists or is not an image. */
    private suspend fun readBytes(page: PdfPage): Result<ByteArray?, DataError.Local> = when (page) {
        is PdfPage.LibraryImage -> {
            val row = safeLocalCall(errorReporter) { documentDao.findById(page.documentId.value) }
            when (row) {
                is Result.Failure -> row
                is Result.Success -> {
                    val entity = row.data
                    if (entity == null || entity.type != DocumentType.IMAGE.name) Result.Success(null) else fileStorage.read(entity.filePath)
                }
            }
        }
        is PdfPage.File -> safeLocalCall(errorReporter) {
            try {
                contentResolver.openInputStream(Uri.parse(page.uri))?.use { it.readBytes() }
            } catch (e: FileNotFoundException) {
                null
            }
        }
    }

    private fun decodeUpright(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = PdfPageLayout.sampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        val orientation = ExifInterface(ByteArrayInputStream(bytes))
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        val matrix = uprightMatrix(orientation) ?: return raw
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (upright !== raw) raw.recycle()
        return upright
    }

    private fun drawPage(pdf: PdfDocument, pageNumber: Int, bitmap: Bitmap) {
        val info = PdfDocument.PageInfo.Builder(PdfPageLayout.PAGE_WIDTH, PdfPageLayout.PAGE_HEIGHT, pageNumber).create()
        val page = pdf.startPage(info)
        try {
            page.canvas.drawColor(Color.WHITE)
            val place = PdfPageLayout.fit(bitmap.width, bitmap.height)
            val area = RectF(place.left, place.top, place.left + place.width, place.top + place.height)
            page.canvas.drawBitmap(bitmap, null, area, Paint(Paint.FILTER_BITMAP_FLAG))
        } finally {
            pdf.finishPage(page)
        }
    }
}
