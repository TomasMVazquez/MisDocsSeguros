package com.applications.toms.misdocsseguros.core.data.migration

data class SchemaEntry(val type: String, val name: String, val sql: String)

/** Tables go first so the rows exist before any trigger could fire on them. */
class SchemaCopyPlan(entries: List<SchemaEntry>) {
    private val copied = entries.filterNot { it.name.startsWith(INTERNAL_PREFIX) }

    val tables: List<SchemaEntry> = copied.filter { it.type == TABLE }
    val dependents: List<SchemaEntry> = copied.filterNot { it.type == TABLE }

    private companion object {
        const val INTERNAL_PREFIX = "sqlite_"
        const val TABLE = "table"
    }
}

fun quoteIdentifier(identifier: String): String = "\"${identifier.replace("\"", "\"\"")}\""

fun insertStatement(table: String, columns: List<String>): String =
    "INSERT INTO ${quoteIdentifier(table)} (${columns.joinToString(",") { quoteIdentifier(it) }}) " +
        "VALUES (${columns.joinToString(",") { "?" }})"
