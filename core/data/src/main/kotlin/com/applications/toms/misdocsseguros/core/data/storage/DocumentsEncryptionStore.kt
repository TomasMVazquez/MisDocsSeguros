package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.security.migration.EncryptionFileStore
import java.io.File
import java.io.FileOutputStream

/**
 * Plain documents from before HU-26 sit in `documents/` under [rootDir] with no `.enc` suffix.
 * An encrypted copy is written beside each one as `<name>.enc` and only then is the plain file removed.
 */
class DocumentsEncryptionStore(private val rootDir: File) : EncryptionFileStore {

    override fun plainNames(): List<String> =
        File(rootDir, DOCUMENTS_DIR).listFiles()
            .orEmpty()
            .filter { it.isFile && !it.name.endsWith(ENCRYPTED_SUFFIX) && !it.name.endsWith(PARTIAL_SUFFIX) }
            .map { "$DOCUMENTS_DIR/${it.name}" }
            .sorted()

    override fun readPlain(name: String): ByteArray = File(rootDir, name).readBytes()

    override fun writeEncrypted(name: String, bytes: ByteArray) {
        val partial = File(rootDir, "$name$ENCRYPTED_SUFFIX$PARTIAL_SUFFIX")
        // Sync before the rename: a power cut must not leave a named file whose bytes never reached the disk.
        FileOutputStream(partial).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        check(partial.renameTo(File(rootDir, "$name$ENCRYPTED_SUFFIX"))) { "No se pudo renombrar el archivo cifrado" }
    }

    override fun deletePlain(name: String) {
        File(rootDir, name).delete()
    }

    override fun freeBytes(): Long = rootDir.usableSpace

    override fun totalPlainBytes(): Long = plainNames().sumOf { File(rootDir, it).length() }

    private companion object {
        const val DOCUMENTS_DIR = "documents"
        const val ENCRYPTED_SUFFIX = ".enc"
        const val PARTIAL_SUFFIX = ".part"
    }
}
