package com.applications.toms.misdocsseguros.core.data.migration

import com.applications.toms.misdocsseguros.core.data.storage.EncryptedDatabaseStore
import java.io.IOException

class FakeEncryptedDatabaseStore(
    private var unencrypted: Boolean = true,
    private val freeBytes: Long = Long.MAX_VALUE,
    private val plainCounts: Map<String, Long> = mapOf("documents" to 10L, "categories" to 3L),
) : EncryptedDatabaseStore {

    var copyFails = false
    var copyMissesRows = false
    var replaced = false
    var discards = 0
    var copyPassphrase: ByteArray? = null
    private var copyCounts: Map<String, Long>? = null

    override fun isUnencrypted(): Boolean = unencrypted

    override fun freeBytes(): Long = freeBytes

    override fun databaseBytes(): Long = 1_000L

    override fun plainRowCounts(): Map<String, Long> = plainCounts

    override fun copyEncrypted(passphrase: ByteArray) {
        if (copyFails) throw IOException("sin espacio")
        copyPassphrase = passphrase
        copyCounts = if (copyMissesRows) plainCounts.mapValues { (_, n) -> n - 1 } else plainCounts
    }

    override fun copyRowCounts(passphrase: ByteArray): Map<String, Long> = copyCounts.orEmpty()

    override fun replaceWithCopy() {
        replaced = true
        unencrypted = false
    }

    override fun discardCopy() {
        discards++
        copyCounts = null
    }
}
