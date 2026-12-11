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
        SQLiteDatabase.openDatabase(databaseFile.path, NO_PASSPHRASE, null, OPEN_OR_CREATE, null).use { source ->
            source.scalar("PRAGMA wal_checkpoint(TRUNCATE)")
            SQLiteDatabase.openDatabase(copyFile.path, passphrase, null, OPEN_OR_CREATE, null).use { target ->
                target.beginTransaction()
                try {
                    copySchemaAndRows(source, target)
                    target.execSQL("PRAGMA user_version = ${source.scalar("PRAGMA user_version")}")
                    target.setTransactionSuccessful()
                } finally {
                    target.endTransaction()
                }
            }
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

    /**
     * Tables first, then their rows, then indexes, triggers and views: a trigger created before the
     * rows would fire on every insert. The passphrase only travels through the open call, never in SQL.
     */
    private fun copySchemaAndRows(source: SQLiteDatabase, target: SQLiteDatabase) {
        val schema = source.rawQuery(
            "SELECT type, name, sql FROM sqlite_master WHERE sql IS NOT NULL AND name NOT LIKE 'sqlite_%' ORDER BY rowid",
            emptyArray<String>(),
        ).use { cursor -> cursor.schemaEntries() }
        val tables = schema.filter { it.type == "table" }
        tables.forEach { target.execSQL(it.sql) }
        tables.forEach { copyRows(source, target, it.name) }
        copySequenceCounters(source, target)
        schema.filter { it.type != "table" }.forEach { target.execSQL(it.sql) }
    }

    private fun copyRows(source: SQLiteDatabase, target: SQLiteDatabase, table: String) {
        val quotedTable = quote(table)
        source.rawQuery("SELECT * FROM $quotedTable", emptyArray<String>()).use { cursor ->
            val columns = cursor.columnNames
            val insert = "INSERT INTO $quotedTable (${columns.joinToString(",") { quote(it) }}) " +
                "VALUES (${columns.joinToString(",") { "?" }})"
            while (cursor.moveToNext()) {
                target.execSQL(insert, Array(columns.size) { index -> cursor.valueAt(index) })
            }
        }
    }

    private fun copySequenceCounters(source: SQLiteDatabase, target: SQLiteDatabase) {
        if (!source.hasTable(SEQUENCE_TABLE)) return
        source.rawQuery("SELECT name, seq FROM $SEQUENCE_TABLE", emptyArray<String>()).use { cursor ->
            while (cursor.moveToNext()) {
                target.execSQL("UPDATE $SEQUENCE_TABLE SET seq = ? WHERE name = ?", arrayOf<Any?>(cursor.getLong(1), cursor.getString(0)))
            }
        }
    }

    private fun SQLiteDatabase.hasTable(name: String): Boolean =
        rawQuery("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?", arrayOf(name)).use { it.moveToFirst() }

    private fun rowCounts(file: File, passphrase: ByteArray): Map<String, Long> =
        SQLiteDatabase.openDatabase(file.path, passphrase, null, SQLiteDatabase.OPEN_READONLY, null).use { db ->
            val tables = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'",
                emptyArray<String>(),
            ).use { cursor -> cursor.column(0) }
            tables.associateWith { table -> db.scalar("SELECT COUNT(*) FROM ${quote(table)}") }
        }

    private fun SQLiteDatabase.scalar(sql: String): Long =
        rawQuery(sql, emptyArray<String>()).use { cursor ->
            check(cursor.moveToFirst()) { "Sin resultados: $sql" }
            cursor.getLong(0)
        }

    private fun Cursor.column(index: Int): List<String> = buildList {
        while (moveToNext()) add(getString(index))
    }

    private fun Cursor.schemaEntries(): List<SchemaEntry> = buildList {
        while (moveToNext()) add(SchemaEntry(getString(0), getString(1), getString(2)))
    }

    private fun Cursor.valueAt(index: Int): Any? = when (getType(index)) {
        Cursor.FIELD_TYPE_NULL -> null
        Cursor.FIELD_TYPE_INTEGER -> getLong(index)
        Cursor.FIELD_TYPE_FLOAT -> getDouble(index)
        Cursor.FIELD_TYPE_BLOB -> getBlob(index)
        else -> getString(index)
    }

    private fun quote(identifier: String): String = "\"${identifier.replace("\"", "\"\"")}\""

    private fun syncFile(file: File) {
        FileOutputStream(file, true).use { it.fd.sync() }
    }

    private fun sidecars(file: File): List<File> = SIDECAR_SUFFIXES.map { File("${file.path}$it") }

    private data class SchemaEntry(val type: String, val name: String, val sql: String)

    private companion object {
        val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
        val NO_PASSPHRASE = ByteArray(0)
        val OPEN_OR_CREATE = SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.CREATE_IF_NECESSARY
        const val COPY_SUFFIX = ".encrypted"
        const val SEQUENCE_TABLE = "sqlite_sequence"
        val SIDECAR_SUFFIXES = listOf("-wal", "-shm", "-journal")
    }
}
