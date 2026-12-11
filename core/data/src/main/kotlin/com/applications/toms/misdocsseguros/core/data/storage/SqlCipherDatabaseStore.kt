package com.applications.toms.misdocsseguros.core.data.storage

import android.database.Cursor
import java.io.DataInputStream
import java.io.File
import java.io.FileOutputStream
import net.zetetic.database.sqlcipher.SQLiteDatabase

class SqlCipherDatabaseStore(private val databaseFile: File) : EncryptedDatabaseStore {

    private val copyFile = File("${databaseFile.path}$COPY_SUFFIX")

    override fun isUnencrypted(): Boolean {
        if (!databaseFile.isFile || databaseFile.length() < SQLITE_HEADER.size) return false
        val header = ByteArray(SQLITE_HEADER.size)
        DataInputStream(databaseFile.inputStream()).use { it.readFully(header) }
        return header.contentEquals(SQLITE_HEADER)
    }

    override fun freeBytes(): Long = databaseFile.parentFile?.usableSpace ?: 0L

    override fun databaseBytes(): Long = sidecars(databaseFile).fold(databaseFile.length()) { total, file -> total + file.length() }

    override fun plainRowCounts(): Map<String, Long> = rowCounts(databaseFile, NO_PASSPHRASE)

    override fun copyEncrypted(passphrase: ByteArray) {
        SQLiteDatabase.openDatabase(databaseFile.path, NO_PASSPHRASE, null, SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.CREATE_IF_NECESSARY, null).use { db ->
            db.scalar("PRAGMA wal_checkpoint(TRUNCATE)")
            val userVersion = db.scalar("PRAGMA user_version")
            val key = String(passphrase, Charsets.US_ASCII).replace("'", "''")
            db.execSQL("ATTACH DATABASE ? AS encrypted KEY '$key'", arrayOf<Any>(copyFile.path))
            db.scalar("SELECT sqlcipher_export('encrypted')")
            db.execSQL("PRAGMA encrypted.user_version = $userVersion")
            db.execSQL("DETACH DATABASE encrypted")
        }
        syncFile(copyFile)
    }

    override fun copyRowCounts(passphrase: ByteArray): Map<String, Long> = rowCounts(copyFile, passphrase)

    override fun replaceWithCopy() {
        sidecars(databaseFile).forEach { it.delete() }
        check(copyFile.renameTo(databaseFile)) { "No se pudo reemplazar la base de datos" }
    }

    override fun discardCopy() {
        (listOf(copyFile) + sidecars(copyFile)).forEach { it.delete() }
    }

    private fun rowCounts(file: File, passphrase: ByteArray): Map<String, Long> =
        SQLiteDatabase.openDatabase(file.path, passphrase, null, SQLiteDatabase.OPEN_READONLY, null).use { db ->
            val tables = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'",
                emptyArray<String>(),
            ).use { cursor -> cursor.column(0) }
            tables.associateWith { table -> db.scalar("SELECT COUNT(*) FROM \"$table\"") }
        }

    private fun SQLiteDatabase.scalar(sql: String): Long =
        rawQuery(sql, emptyArray<String>()).use { cursor ->
            check(cursor.moveToFirst()) { "Sin resultados: $sql" }
            cursor.getLong(0)
        }

    private fun Cursor.column(index: Int): List<String> = buildList {
        while (moveToNext()) add(getString(index))
    }

    private fun syncFile(file: File) {
        FileOutputStream(file, true).use { it.fd.sync() }
    }

    private fun sidecars(file: File): List<File> = SIDECAR_SUFFIXES.map { File("${file.path}$it") }

    private companion object {
        val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
        val NO_PASSPHRASE = ByteArray(0)
        const val COPY_SUFFIX = ".encrypted"
        val SIDECAR_SUFFIXES = listOf("-wal", "-shm", "-journal")
    }
}
