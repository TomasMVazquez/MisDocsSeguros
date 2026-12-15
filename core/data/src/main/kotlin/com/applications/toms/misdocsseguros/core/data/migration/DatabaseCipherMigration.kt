package com.applications.toms.misdocsseguros.core.data.migration

import com.applications.toms.misdocsseguros.core.data.storage.EncryptedDatabaseStore

class DatabaseCipherMigration(private val store: EncryptedDatabaseStore) {

    operator fun invoke(passphrase: ByteArray): DatabaseMigrationResult {
        if (!store.isUnencrypted()) return DatabaseMigrationResult.AlreadyEncrypted
        if (store.freeBytes() < store.databaseBytes()) return DatabaseMigrationResult.NotEnoughSpace
        return try {
            store.discardCopy()
            store.copyEncrypted(passphrase)
            if (store.copyRowCounts(passphrase) == store.plainRowCounts()) {
                store.replaceWithCopy()
                DatabaseMigrationResult.Migrated
            } else {
                store.discardCopy()
                DatabaseMigrationResult.Interrupted
            }
        } catch (_: Exception) {
            store.discardCopy()
            DatabaseMigrationResult.Interrupted
        }
    }
}
