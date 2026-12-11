package com.applications.toms.misdocsseguros.core.security.migration

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MigrateEncryptionUseCase(
    private val store: EncryptionFileStore,
    private val cipher: FileCipher,
) {

    /** [onProgress] gets (files done, files total) before each file, so an interrupted run resumes from the first plain file. */
    operator fun invoke(onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }): MigrationResult {
        if (store.freeBytes() < store.totalPlainBytes()) return MigrationResult.NotEnoughSpace
        val names = store.plainNames()
        var migrated = 0
        for (name in names) {
            onProgress(migrated, names.size)
            try {
                val plain = store.readPlain(name)
                val encrypted = encrypt(plain)
                check(decrypt(encrypted).contentEquals(plain)) { "La verificación del cifrado falló" }
                store.writeEncrypted(name, encrypted)
            } catch (_: Exception) {
                return MigrationResult.Interrupted(migrated)
            }
            store.deletePlain(name)
            migrated++
        }
        onProgress(migrated, names.size)
        return MigrationResult.Done(migrated)
    }

    private fun encrypt(plain: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        cipher.encrypt(ByteArrayInputStream(plain), out)
        return out.toByteArray()
    }

    private fun decrypt(encrypted: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        cipher.decrypt(ByteArrayInputStream(encrypted), out)
        return out.toByteArray()
    }
}
