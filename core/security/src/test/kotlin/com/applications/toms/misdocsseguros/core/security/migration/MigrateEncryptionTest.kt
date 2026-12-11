package com.applications.toms.misdocsseguros.core.security.migration

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import javax.crypto.KeyGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MigrateEncryptionTest {

    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cipher = FileCipher(key)

    @Test
    fun `given plain files, when migrating, then each becomes encrypted and the plain copy is removed`() {
        // Given
        val store = InMemoryFileStore(mapOf("dni.jpg" to "foto".toByteArray(), "nomina.pdf" to "pdf".toByteArray()))

        // When
        val result = MigrateEncryptionUseCase(store, cipher).invoke()

        // Then
        assertEquals(MigrationResult.Done(2), result)
        assertTrue(store.plainNames().isEmpty())
        assertArrayEquals("foto".toByteArray(), decryptStored(store, "dni.jpg"))
    }

    @Test
    fun `given a write that fails, when migrating, then the plain file stays and the next run finishes`() {
        // Given
        val store = InMemoryFileStore(mapOf("a.jpg" to "uno".toByteArray(), "b.jpg" to "dos".toByteArray()))
        store.failWriteOn = "b.jpg"

        // When
        val first = MigrateEncryptionUseCase(store, cipher).invoke()
        store.failWriteOn = null
        val second = MigrateEncryptionUseCase(store, cipher).invoke()

        // Then
        assertTrue(first is MigrationResult.Interrupted)
        assertEquals(MigrationResult.Done(1), second)
        assertTrue(store.plainNames().isEmpty())
    }

    @Test
    fun `given not enough free space, when migrating, then nothing starts and it reports no space`() {
        // Given
        val store = InMemoryFileStore(mapOf("a.jpg" to "uno".toByteArray()), freeBytes = 1)

        // When
        val result = MigrateEncryptionUseCase(store, cipher).invoke()

        // Then
        assertEquals(MigrationResult.NotEnoughSpace, result)
        assertEquals(listOf("a.jpg"), store.plainNames())
    }

    @Test
    fun `given two plain files, when migrating, then progress is reported before each file and at the end`() {
        // Given
        val store = InMemoryFileStore(mapOf("a.jpg" to "uno".toByteArray(), "b.jpg" to "dos".toByteArray()))
        val progress = mutableListOf<Pair<Int, Int>>()

        // When
        MigrateEncryptionUseCase(store, cipher).invoke { done, total -> progress += done to total }

        // Then
        assertEquals(listOf(0 to 2, 1 to 2, 2 to 2), progress)
    }

    private fun decryptStored(store: InMemoryFileStore, name: String): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        cipher.decrypt(java.io.ByteArrayInputStream(store.read("$name.enc")), out)
        return out.toByteArray()
    }
}

class InMemoryFileStore(
    initial: Map<String, ByteArray>,
    private val freeBytes: Long = Long.MAX_VALUE,
) : EncryptionFileStore {
    private val plain = initial.toMutableMap()
    private val encrypted = mutableMapOf<String, ByteArray>()
    var failWriteOn: String? = null

    fun read(name: String): ByteArray = encrypted.getValue(name)

    override fun plainNames(): List<String> = plain.keys.sorted()
    override fun readPlain(name: String): ByteArray = plain.getValue(name)
    override fun writeEncrypted(name: String, bytes: ByteArray) {
        if (name == failWriteOn) error("disco lleno")
        encrypted["$name.enc"] = bytes
    }
    override fun deletePlain(name: String) { plain.remove(name) }
    override fun freeBytes(): Long = freeBytes
    override fun totalPlainBytes(): Long = plain.values.sumOf { it.size.toLong() }
}
