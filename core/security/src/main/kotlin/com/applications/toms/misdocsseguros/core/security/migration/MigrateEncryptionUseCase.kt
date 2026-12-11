package com.applications.toms.misdocsseguros.core.security.migration

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MigrateEncryptionUseCase(
    private val store: EncryptionFileStore,
    private val cipher: FileCipher,
) {

    operator fun invoke(): MigrationResult {
        if (store.freeBytes() < store.totalPlainBytes()) return MigrationResult.NotEnoughSpace
        var migrated = 0
        for (name in store.plainNames()) {
            val plain = store.readPlain(name)
            try {
                val encrypted = encrypt(plain)
                check(decrypt(encrypted).contentEquals(plain)) { "La verificación del cifrado falló" }
                store.writeEncrypted(name, encrypted)
            } catch (_: Exception) {
                return MigrationResult.Interrupted(migrated)
            }
            store.deletePlain(name)
            migrated++
        }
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
