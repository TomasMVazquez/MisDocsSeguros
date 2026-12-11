package com.applications.toms.misdocsseguros.core.data.storage

interface EncryptedDatabaseStore {
    fun isUnencrypted(): Boolean
    fun freeBytes(): Long
    fun databaseBytes(): Long
    fun plainRowCounts(): Map<String, Long>
    fun copyEncrypted(passphrase: ByteArray)
    fun copyRowCounts(passphrase: ByteArray): Map<String, Long>
    fun replaceWithCopy()
    fun discardCopy()
}
