package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream
import java.nio.file.InvalidPathException
import kotlinx.coroutines.withContext

/**
 * Files under an internal [rootDir] addressed by relative paths, so Room only ever stores
 * relative paths. Paths that escape [rootDir] (`../`) are rejected.
 */
class FileStorage(
    private val rootDir: File,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
    private val usableSpace: () -> Long = { rootDir.usableSpace },
) {
    fun hasSpaceFor(bytes: Long): Boolean = usableSpace() >= bytes

    /** Streams [openInput] into [relativePath]; on failure the partial file is removed. */
    suspend fun copyFrom(relativePath: String, openInput: () -> InputStream): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            val result = safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                file.parentFile?.mkdirs()
                openInput().use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                Unit
            }
            // A rejected path never created a file, and resolving it again would throw.
            if (result is Result.Failure && result.error != DataError.Local.PERMISSION_DENIED) {
                resolve(relativePath).delete()
            }
            result
        }

    suspend fun move(fromRelativePath: String, toRelativePath: String): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val target = resolve(toRelativePath)
                target.parentFile?.mkdirs()
                if (!resolve(fromRelativePath).renameTo(target)) throw java.io.IOException("Rename failed")
            }
        }

    /** Absolute path without touching the disk, so callers on the main thread can use it; null outside the root. */
    fun pathOf(relativePath: String): String? {
        val root = rootDir.absoluteFile.toPath().normalize()
        val path = try {
            root.resolve(relativePath).normalize()
        } catch (e: InvalidPathException) {
            return null
        }
        return path.takeIf { it.startsWith(root) && it != root }?.toString()
    }

    /** NOT_FOUND when the file is missing or unreadable; PERMISSION_DENIED outside the root. */
    suspend fun readablePath(relativePath: String): Result<String, DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                if (!file.isFile || !file.canRead()) throw FileNotFoundException(relativePath)
                file.path
            }
        }

    fun exists(relativePath: String): Boolean = resolve(relativePath).exists()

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
                val file = resolve(relativePath)
                // A missing file is already deleted; one that survives delete() is a real failure.
                if (!file.delete() && file.exists()) throw java.io.IOException("Delete failed")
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
