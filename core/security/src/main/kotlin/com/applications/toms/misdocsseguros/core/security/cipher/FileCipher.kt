package com.applications.toms.misdocsseguros.core.security.cipher

import java.io.InputStream
import java.io.OutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.spec.GCMParameterSpec

class FileCipher(
    private val key: SecretKey,
) {

    fun encrypt(input: InputStream, output: OutputStream) {
        // The Keystore picks the IV itself (randomized encryption is required by default) and refuses one we pass in.
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key) }
        output.write(cipher.iv)
        CipherOutputStream(output, cipher).use { input.copyTo(it) }
    }

    fun decrypt(input: InputStream, output: OutputStream) {
        val iv = ByteArray(IV_BYTES)
        check(input.readNBytes(iv, 0, IV_BYTES) == IV_BYTES) { "Archivo cifrado incompleto" }
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
        CipherInputStream(input, cipher).use { it.copyTo(output) }
    }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}
