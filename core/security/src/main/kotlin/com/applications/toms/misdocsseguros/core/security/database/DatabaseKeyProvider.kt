package com.applications.toms.misdocsseguros.core.security.database

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom

class DatabaseKeyProvider(
    private val keyFile: File,
    private val cipher: FileCipher,
    private val random: SecureRandom = SecureRandom(),
) {

    fun passphrase(): ByteArray = rawKey().toHexString().toByteArray(Charsets.US_ASCII)

    private fun rawKey(): ByteArray = if (keyFile.isFile) unwrap(keyFile.readBytes()) else createAndStore()

    private fun createAndStore(): ByteArray {
        val raw = ByteArray(KEY_BYTES).also(random::nextBytes)
        val wrapped = ByteArrayOutputStream().also { cipher.encrypt(ByteArrayInputStream(raw), it) }.toByteArray()
        val partial = File("${keyFile.path}$PARTIAL_SUFFIX")
        FileOutputStream(partial).use { out ->
            out.write(wrapped)
            out.fd.sync()
        }
        check(partial.renameTo(keyFile)) { "No se pudo guardar la clave de la base de datos" }
        return raw
    }

    private fun unwrap(wrapped: ByteArray): ByteArray =
        ByteArrayOutputStream().also { cipher.decrypt(ByteArrayInputStream(wrapped), it) }.toByteArray()

    private companion object {
        const val KEY_BYTES = 32
        const val PARTIAL_SUFFIX = ".part"
    }
}
