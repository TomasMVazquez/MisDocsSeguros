package com.applications.toms.misdocsseguros.feature.library.data.image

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
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PDF_SUFFIX
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import java.io.IOException
import kotlinx.coroutines.withContext

class PdfDocumentComposer(
    private val documentDao: DocumentDao,
    private val fileStorage: FileStorage,
    private val platform: PdfPlatform,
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
        val builder = platform.newBuilder()
        try {
            for (page in pages) {
                val bytes = when (val read = readBytes(page)) {
                    is Result.Success -> read.data ?: return Result.Failure(ComposePdfError.Unreadable)
                    is Result.Failure -> return Result.Failure(ComposePdfError.Storage(read.error))
                }
                if (!builder.addPage(bytes)) return Result.Failure(ComposePdfError.Unreadable)
            }
            val written = safeLocalCall(errorReporter) {
                val output = platform.openOutput(targetUri) ?: throw IOException("No output stream")
                output.use { builder.writeTo(it) }
            }
            return when (written) {
                is Result.Success -> Result.Success(Unit)
                is Result.Failure -> Result.Failure(ComposePdfError.Storage(written.error))
            }
        } finally {
            builder.close()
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
        is PdfPage.File -> safeLocalCall(errorReporter) { platform.readExternalImage(page.uri) }
    }
}
