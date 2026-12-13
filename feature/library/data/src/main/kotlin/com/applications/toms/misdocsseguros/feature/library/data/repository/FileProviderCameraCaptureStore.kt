package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import java.io.File
import kotlinx.coroutines.withContext

/** Files live in `cacheDir/camera`, the only folder `camera_paths.xml` shares through the FileProvider. */
class FileProviderCameraCaptureStore(
    cacheDir: File,
    private val authority: String,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
    private val uriFor: (File) -> String,
) : CameraCaptureStore {

    private val captureDir = File(cacheDir, CAPTURE_FOLDER)

    override suspend fun createTarget(): Result<String, DataError.Local> = withContext(dispatchers.io) {
        safeLocalCall(errorReporter) {
            captureDir.mkdirs()
            uriFor(File.createTempFile(FILE_PREFIX, FILE_SUFFIX, captureDir))
        }
    }

    override suspend fun hasContent(uri: String): Boolean = withContext(dispatchers.io) {
        fileOf(uri)?.let { it.isFile && it.length() > 0 } ?: false
    }

    override fun discard(uri: String) {
        fileOf(uri)?.delete()
    }

    override suspend fun discardAllExcept(keepUri: String?) = withContext(dispatchers.io) {
        val keep = keepUri?.let(::fileOf)
        captureDir.listFiles()?.filter { it != keep }?.forEach { it.delete() }
        Unit
    }

    private fun fileOf(uri: String): File? {
        if (!uri.startsWith("content://$authority/")) return null
        val name = uri.substringAfterLast('/')
        return if (name.isEmpty() || name == "." || name == "..") null else File(captureDir, name)
    }

    private companion object {
        const val CAPTURE_FOLDER = "camera"
        const val FILE_PREFIX = "photo_"
        const val FILE_SUFFIX = ".jpg"
    }
}
