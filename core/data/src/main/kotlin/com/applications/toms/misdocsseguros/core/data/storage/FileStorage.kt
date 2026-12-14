package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.InvalidPathException
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.withContext

/**
 * Files under an internal [rootDir] addressed by relative paths, so Room only ever stores
 * relative paths. Paths that escape [rootDir] (`../`) are rejected.
 */
class FileStorage(
    private val rootDir: File,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
    private val cipher: FileCipher,
    private val tempDir: File,
    private val usableSpace: () -> Long = { rootDir.usableSpace },
) {
    fun hasSpaceFor(bytes: Long): Boolean = usableSpace() >= bytes

    /** Streams [openInput] into [relativePath]; on failure the partial file is removed. */
    suspend fun copyFrom(relativePath: String, openInput: () -> InputStream): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            val result = safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                file.parentFile?.mkdirs()
                openInput().use { input -> encryptVerified(file, input) }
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

    /**
     * Decrypts [relativePath] into a temporary file for viewers that need a real file (PdfRenderer).
     * The caller deletes it with [deleteTemporary] when the viewer closes.
     * NOT_FOUND when the file is missing or unreadable; PERMISSION_DENIED outside the root.
     */
    suspend fun readablePath(relativePath: String): Result<String, DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                if (!file.isFile || !file.canRead()) throw FileNotFoundException(relativePath)
                tempDir.mkdirs()
                val temp = File(tempDir, "${UUID.randomUUID()}.${file.name.removeSuffix(ENCRYPTED_SUFFIX).substringAfterLast('.')}")
                try {
                    file.inputStream().use { input -> temp.outputStream().use { cipher.decrypt(input, it) } }
                } catch (e: Exception) {
                    temp.delete()
                    throw e
                }
                temp.path
            }
        }

    /** Writes the decrypted bytes of [relativePath] to [target]; a failed copy leaves no partial [target]. */
    suspend fun decryptTo(relativePath: String, target: File): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val source = resolve(relativePath)
                if (!source.isFile || !source.canRead()) throw FileNotFoundException(relativePath)
                target.parentFile?.mkdirs()
                try {
                    source.inputStream().use { input -> target.outputStream().use { cipher.decrypt(input, it) } }
                } catch (e: Exception) {
                    target.delete()
                    throw e
                }
            }
        }

    /** Removes a file made by [readablePath]; anything outside the temporary folder is left alone. */
    fun discardTemporary(path: String) {
        val file = File(path).canonicalFile
        if (file.parentFile == tempDir.canonicalFile) file.delete()
    }

    /** Decrypting the written file, not the buffer, is what proves the bytes on disk are the input. */
    private fun encryptVerified(file: File, input: java.io.InputStream) {
        val plainDigest = MessageDigest.getInstance("SHA-256")
        file.outputStream().use { output ->
            DigestInputStream(input, plainDigest).use { cipher.encrypt(it, output) }
        }
        val check = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { encrypted ->
            cipher.decrypt(encrypted, DigestOutputStream(DiscardOutput, check))
        }
        check(check.digest().contentEquals(plainDigest.digest())) { "La verificación del cifrado falló" }
    }

    private companion object {
        const val ENCRYPTED_SUFFIX = ".enc"
    }

    private object DiscardOutput : OutputStream() {
        override fun write(b: Int) = Unit
        override fun write(b: ByteArray, off: Int, len: Int) = Unit
    }

    fun exists(relativePath: String): Boolean = resolve(relativePath).exists()

    suspend fun write(relativePath: String, bytes: ByteArray): EmptyResult<DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val file = resolve(relativePath)
                file.parentFile?.mkdirs()
                encryptVerified(file, bytes.inputStream())
            }
        }

    suspend fun read(relativePath: String): Result<ByteArray, DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                ByteArrayOutputStream().also { out -> resolve(relativePath).inputStream().use { cipher.decrypt(it, out) } }
                    .toByteArray()
            }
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
