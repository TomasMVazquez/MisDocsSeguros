package com.applications.toms.misdocsseguros.core.data.migration

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DatabaseCipherMigrationTest {

    private val passphrase = "clave".toByteArray()

    @Test
    fun `given a plain database, when migrating, then the copy is verified and replaces the original`() {
        // Given
        val store = FakeEncryptedDatabaseStore()

        // When
        val result = DatabaseCipherMigration(store)(passphrase)

        // Then
        assertEquals(DatabaseMigrationResult.Migrated, result)
        assertTrue(store.replaced)
        assertArrayEquals(passphrase, store.copyPassphrase)
    }

    @Test
    fun `given a copy with a row missing, when migrating, then the original stays and the copy is discarded`() {
        // Given
        val store = FakeEncryptedDatabaseStore().apply { copyMissesRows = true }

        // When
        val result = DatabaseCipherMigration(store)(passphrase)

        // Then
        assertEquals(DatabaseMigrationResult.Interrupted, result)
        assertFalse(store.replaced)
        assertTrue(store.discards > 0)
    }

    @Test
    fun `given a copy that fails halfway, when migrating, then the original stays and the copy is discarded`() {
        // Given
        val store = FakeEncryptedDatabaseStore().apply { copyFails = true }

        // When
        val result = DatabaseCipherMigration(store)(passphrase)

        // Then
        assertEquals(DatabaseMigrationResult.Interrupted, result)
        assertFalse(store.replaced)
        assertTrue(store.discards > 0)
    }

    @Test
    fun `given too little free space, when migrating, then no copy is started`() {
        // Given
        val store = FakeEncryptedDatabaseStore(freeBytes = 10L)

        // When
        val result = DatabaseCipherMigration(store)(passphrase)

        // Then
        assertEquals(DatabaseMigrationResult.NotEnoughSpace, result)
        assertEquals(null, store.copyPassphrase)
        assertFalse(store.replaced)
    }

    @Test
    fun `given a database already encrypted, when migrating, then nothing is touched`() {
        // Given
        val store = FakeEncryptedDatabaseStore(unencrypted = false)

        // When
        val result = DatabaseCipherMigration(store)(passphrase)

        // Then
        assertEquals(DatabaseMigrationResult.AlreadyEncrypted, result)
        assertEquals(0, store.discards)
        assertFalse(store.replaced)
    }
}
