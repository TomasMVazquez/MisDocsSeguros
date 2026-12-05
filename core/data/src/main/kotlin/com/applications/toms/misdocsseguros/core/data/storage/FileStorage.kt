package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import java.io.File
import kotlinx.coroutines.withContext

/**
 * Files under an internal [rootDir] addressed by relative paths, so Room only ever stores
 * relative paths. Paths that escape [rootDir] (`../`) are rejected.
 */
class FileStorage(
    private val rootDir: File,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) {
    suspend fun write(relativePath: String, bytes: ByteArray): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                file.parentFile?.mkdirs()
                file.writeBytes(bytes)
            }
        }

    suspend fun read(relativePath: String): Result<ByteArray, DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) { resolve(relativePath).readBytes() }
        }

    suspend fun delete(relativePath: String): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                resolve(relativePath).delete()
                Unit
            }
        }

    private fun resolve(relativePath: String): File {
        val root = rootDir.canonicalFile
        val file = File(root, relativePath).canonicalFile
        if (!file.path.startsWith(root.path + File.separator)) {
            throw SecurityException("Path outside storage root")
        }
        return file
    }
}
