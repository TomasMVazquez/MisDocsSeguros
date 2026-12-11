package com.applications.toms.misdocsseguros.core.security.cipher

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FileCipherTest {

    private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cipher = FileCipher(key)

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

    @Test
    fun `given some bytes, when encrypting and decrypting, then the original bytes come back`() {
        // Given
        val plain = "DNI 12345678Z".toByteArray()

        // When
        val result = decrypt(encrypt(plain))

        // Then
        assertArrayEquals(plain, result)
    }

    @Test
    fun `given the same bytes twice, when encrypting, then the results differ`() {
        // Given
        val plain = "nómina".toByteArray()

        // When
        val first = encrypt(plain)
        val second = encrypt(plain)

        // Then
        assertNotEquals(first.toList(), second.toList())
    }

    @Test
    fun `given encrypted bytes, when reading them, then the plain text is not visible`() {
        // Given
        val plain = "PASAPORTE".toByteArray()

        // When
        val encrypted = encrypt(plain)

        // Then
        assertFalse(String(encrypted, Charsets.ISO_8859_1).contains("PASAPORTE"))
    }

    @Test
    fun `given a tampered byte, when decrypting, then it fails instead of returning garbage`() {
        // Given
        val encrypted = encrypt("contrato".toByteArray())
        encrypted[encrypted.size - 1] = (encrypted[encrypted.size - 1].toInt() xor 1).toByte()

        // When / Then
        assertThrows(Exception::class.java) { decrypt(encrypted) }
    }

    @Test
    fun `given input shorter than the iv, when decrypting, then it fails`() {
        // When / Then
        assertThrows(IllegalStateException::class.java) { decrypt(ByteArray(5)) }
    }
}
