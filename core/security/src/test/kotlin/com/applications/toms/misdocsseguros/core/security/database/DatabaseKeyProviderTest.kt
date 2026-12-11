package com.applications.toms.misdocsseguros.core.security.database

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import javax.crypto.KeyGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DatabaseKeyProviderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val masterKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    @Test
    fun `given no key yet, when the passphrase is asked twice, then the same passphrase comes back`() {
        // Given
        val keyFile = tempFolder.root.resolve("database.key")
        val first = DatabaseKeyProvider(keyFile, FileCipher(masterKey)).passphrase()

        // When
        val second = DatabaseKeyProvider(keyFile, FileCipher(masterKey)).passphrase()

        // Then
        assertArrayEquals(first, second)
    }

    @Test
    fun `given a fresh install, when the passphrase is created, then the key file does not hold it in clear`() {
        // Given
        val keyFile = tempFolder.root.resolve("database.key")

        // When
        val passphrase = DatabaseKeyProvider(keyFile, FileCipher(masterKey)).passphrase()

        // Then
        val stored = String(keyFile.readBytes(), Charsets.ISO_8859_1)
        assertFalse(stored.contains(String(passphrase, Charsets.US_ASCII)))
    }

    @Test
    fun `given two installs, when each creates its key, then the passphrases differ`() {
        // Given
        val first = DatabaseKeyProvider(tempFolder.root.resolve("a.key"), FileCipher(masterKey)).passphrase()

        // When
        val second = DatabaseKeyProvider(tempFolder.root.resolve("b.key"), FileCipher(masterKey)).passphrase()

        // Then
        assertNotEquals(String(first, Charsets.US_ASCII), String(second, Charsets.US_ASCII))
    }
}
