package com.applications.toms.misdocsseguros.core.security.migration

interface EncryptionFileStore {
    fun plainNames(): List<String>
    fun readPlain(name: String): ByteArray
    fun writeEncrypted(name: String, bytes: ByteArray)
    fun deletePlain(name: String)
    fun freeBytes(): Long
    fun totalPlainBytes(): Long
}
