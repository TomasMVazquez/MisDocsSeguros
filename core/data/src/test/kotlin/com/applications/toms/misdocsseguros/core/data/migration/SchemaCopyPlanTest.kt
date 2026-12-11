package com.applications.toms.misdocsseguros.core.data.migration

import org.junit.Assert.assertEquals
import org.junit.Test

class SchemaCopyPlanTest {

    private val documents = SchemaEntry("table", "documents", "CREATE TABLE documents (id INTEGER)")
    private val categories = SchemaEntry("table", "categories", "CREATE TABLE categories (id INTEGER)")
    private val index = SchemaEntry("index", "index_documents_id", "CREATE INDEX index_documents_id ON documents (id)")
    private val trigger = SchemaEntry("trigger", "documents_audit", "CREATE TRIGGER documents_audit AFTER INSERT ON documents BEGIN SELECT 1; END")
    private val internalTable = SchemaEntry("table", "sqlite_sequence", "CREATE TABLE sqlite_sequence(name,seq)")

    @Test
    fun `given indexes and triggers listed between tables, when planning, then tables come first and the rest after`() {
        // Given
        val entries = listOf(documents, index, categories, trigger)

        // When
        val plan = SchemaCopyPlan(entries)

        // Then
        assertEquals(listOf(documents, categories), plan.tables)
        assertEquals(listOf(index, trigger), plan.dependents)
    }

    @Test
    fun `given sqlite internal tables, when planning, then they are left out`() {
        // Given
        val entries = listOf(documents, internalTable)

        // When
        val plan = SchemaCopyPlan(entries)

        // Then
        assertEquals(listOf(documents), plan.tables)
        assertEquals(emptyList<SchemaEntry>(), plan.dependents)
    }

    @Test
    fun `given an identifier with a double quote, when quoting it, then the quote is doubled`() {
        // Given
        val identifier = "do\"cs"

        // When
        val quoted = quoteIdentifier(identifier)

        // Then
        assertEquals("\"do\"\"cs\"", quoted)
    }

    @Test
    fun `given a table and its columns, when building the insert, then every column gets a placeholder`() {
        // Given
        val columns = listOf("id", "name")

        // When
        val statement = insertStatement("documents", columns)

        // Then
        assertEquals("INSERT INTO \"documents\" (\"id\",\"name\") VALUES (?,?)", statement)
    }
}
