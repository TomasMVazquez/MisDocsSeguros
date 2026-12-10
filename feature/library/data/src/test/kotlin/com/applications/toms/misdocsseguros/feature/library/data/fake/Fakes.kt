package com.applications.toms.misdocsseguros.feature.library.data.fake

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.data.source.DocumentSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfInspector
import java.io.ByteArrayInputStream
import java.io.InputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeDocumentDao : DocumentDao {
    val rows = MutableStateFlow<List<DocumentEntity>>(emptyList())
    var insertFailure: Exception? = null
    var suspendInsertForever = false

    override fun observeAll(): Flow<List<DocumentEntity>> = rows

    override suspend fun findById(id: String): DocumentEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(document: DocumentEntity) {
        insertFailure?.let { throw it }
        if (suspendInsertForever) awaitCancellation()
        rows.value = rows.value + document
    }

    var deleteFailure: Exception? = null

    override suspend fun deleteById(id: String): Int {
        deleteFailure?.let { throw it }
        val before = rows.value.size
        rows.value = rows.value.filterNot { it.id == id }
        return before - rows.value.size
    }

    override suspend fun countInCategory(categoryId: Long): Int = rows.value.count { it.categoryId == categoryId }

    var moveFailure: Exception? = null

    override suspend fun moveToCategory(fromId: Long, toId: Long): Int {
        moveFailure?.let { throw it }
        val matches = rows.value.count { it.categoryId == fromId }
        rows.value = rows.value.map { if (it.categoryId == fromId) it.copy(categoryId = toId) else it }
        return matches
    }

    var updateFailure: Exception? = null

    override suspend fun updateNameAndCategory(id: String, name: String, categoryId: Long): Int {
        updateFailure?.let { throw it }
        val matches = rows.value.count { it.id == id }
        rows.value = rows.value.map { if (it.id == id) it.copy(name = name, categoryId = categoryId) else it }
        return matches
    }
}

class FakeCategoryDao(rows: List<CategoryEntity>) : CategoryDao {
    private val flow = MutableStateFlow(rows)

    fun setRows(rows: List<CategoryEntity>) {
        flow.value = rows
    }

    var insertFailure: Exception? = null
    var lastPositionFailure: Exception? = null
    var updateFailure: Exception? = null
    var deleteFailure: Exception? = null

    override fun observeAll(): Flow<List<CategoryEntity>> = flow.map { rows -> rows.sortedBy { it.position } }

    override suspend fun findAll(): List<CategoryEntity> = flow.value.sortedBy { it.position }

    override suspend fun updateAll(categories: List<CategoryEntity>) {
        updateFailure?.let { throw it }
        val byId = categories.associateBy { it.id }
        flow.value = flow.value.map { byId[it.id] ?: it }
    }

    override suspend fun insert(category: CategoryEntity): Long {
        insertFailure?.let { throw it }
        val id = (flow.value.maxOfOrNull { it.id } ?: 0) + 1
        flow.value = flow.value + category.copy(id = id)
        return id
    }

    override suspend fun lastPosition(): Int {
        lastPositionFailure?.let { throw it }
        return flow.value.maxOfOrNull { it.position } ?: -1
    }

    override suspend fun findById(id: Long): CategoryEntity? = flow.value.firstOrNull { it.id == id }

    override suspend fun findPredefinedId(key: String): Long? = flow.value.firstOrNull { it.predefinedKey == key }?.id

    override suspend fun updateName(id: Long, name: String): Int {
        updateFailure?.let { throw it }
        val matches = flow.value.count { it.id == id }
        flow.value = flow.value.map { if (it.id == id) it.copy(name = name) else it }
        return matches
    }

    override suspend fun updateNameAndIcon(id: Long, name: String, iconKey: String): Int {
        updateFailure?.let { throw it }
        val matches = flow.value.count { it.id == id }
        flow.value = flow.value.map { if (it.id == id) it.copy(name = name, iconKey = iconKey) else it }
        return matches
    }

    override suspend fun deleteById(id: Long): Int {
        deleteFailure?.let { throw it }
        val before = flow.value.size
        flow.value = flow.value.filterNot { it.id == id }
        return before - flow.value.size
    }
}

class FakeSourceReader(
    var bytes: ByteArray = ByteArray(1_000) { 1 },
    var mimeType: String? = "image/jpeg",
    var size: Long? = 1_000,
    var openFailure: Exception? = null,
    var onOpen: () -> Unit = {},
    var displayName: String? = "DNI.jpg",
    var metadataFailure: Exception? = null,
) : DocumentSourceReader {
    override fun sizeInBytes(uri: String): Long? = size
    override fun mimeType(uri: String): String? {
        metadataFailure?.let { throw it }
        return mimeType
    }
    override fun displayName(uri: String): String? = displayName
    override fun open(uri: String): InputStream {
        openFailure?.let { throw it }
        onOpen()
        return ByteArrayInputStream(bytes)
    }
}

class FakeErrorReporter : ErrorReporter {
    override fun recordNonFatal(throwable: Throwable, tag: String) = Unit
}

class TestAppDispatchers(dispatcher: CoroutineDispatcher) : AppDispatchers {
    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
    override val main: CoroutineDispatcher = dispatcher
}

class FakePdfInspector(var readable: Boolean = true, var failure: Exception? = null) : PdfInspector {
    val checkedUris = mutableListOf<String>()

    override fun isReadable(uri: String): Boolean {
        checkedUris += uri
        failure?.let { throw it }
        return readable
    }
}
