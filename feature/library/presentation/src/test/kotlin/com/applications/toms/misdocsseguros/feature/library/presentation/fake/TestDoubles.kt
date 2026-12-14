package com.applications.toms.misdocsseguros.feature.library.presentation.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PhotoCropper
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}

val predefinedCategories: List<Category> = PredefinedCategory.entries.mapIndexed { index, type ->
    Category.Predefined(CategoryId(index + 1L), type)
}

fun document(id: String, name: String, categoryId: Long, createdAtMillis: Long) = Document(
    id = DocumentId(id),
    name = name,
    categoryId = CategoryId(categoryId),
    type = DocumentType.IMAGE,
    filePath = "documents/$id.jpg",
    createdAt = Instant.fromEpochMilliseconds(createdAtMillis),
)

/** Documents arrive only when the test emits them, to observe the loading state. */
class FakeDocumentRepository : DocumentRepository {
    val documents = MutableSharedFlow<List<Document>>(replay = 1)
    var importResult: Result<Document, DataError.Local>? = null
    var importGate: CompletableDeferred<Unit>? = null
    val importCalls = mutableListOf<Triple<ImportSource, String, CategoryId>>()
    var inspectResult: Result<SourceInfo, InspectSourceError> = Result.Success(SourceInfo(DocumentType.IMAGE, null))

    override fun observeDocuments(): Flow<List<Document>> = documents

    override suspend fun importDocument(
        source: ImportSource,
        name: String,
        categoryId: CategoryId,
    ): Result<Document, DataError.Local> {
        importCalls += Triple(source, name, categoryId)
        importGate?.await()
        return importResult ?: Result.Success(document("new", name, categoryId.value, 0))
    }

    val inspectCalls = mutableListOf<ImportSource>()

    override suspend fun inspectSource(source: ImportSource): Result<SourceInfo, InspectSourceError> {
        inspectCalls += source
        return inspectResult
    }

    var openResult: Result<DocumentFile, DataError.Local> = Result.Failure(DataError.Local.NOT_FOUND)
    var openGate: CompletableDeferred<Unit>? = null
    val openCalls = mutableListOf<DocumentId>()

    override suspend fun openDocument(id: DocumentId): Result<DocumentFile, DataError.Local> {
        openCalls += id
        openGate?.await()
        return openResult
    }

    var deleteResult: EmptyResult<DataError.Local> = Result.Success(Unit)
    var deleteGate: CompletableDeferred<Unit>? = null
    val deleteCalls = mutableListOf<DocumentId>()

    override suspend fun deleteDocument(id: DocumentId): EmptyResult<DataError.Local> {
        deleteCalls += id
        deleteGate?.await()
        return deleteResult
    }

    var updateResult: EmptyResult<DataError.Local> = Result.Success(Unit)
    var updateGate: CompletableDeferred<Unit>? = null
    val updateCalls = mutableListOf<Triple<DocumentId, String, CategoryId>>()

    override suspend fun updateDocument(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<DataError.Local> {
        updateCalls += Triple(id, name, categoryId)
        updateGate?.await()
        return updateResult
    }
}

class FakeShareFileStore : ShareFileStore {
    val prepared = mutableListOf<Pair<Document, String>>()
    var failure: DataError.Local? = null
    var gate: CompletableDeferred<Unit>? = null
    var clearCalls = 0

    override suspend fun prepare(document: Document, fileName: String): Result<String, DataError.Local> {
        gate?.await()
        failure?.let { return Result.Failure(it) }
        prepared += document to fileName
        return Result.Success("content://share/$fileName")
    }

    val watermarked = mutableListOf<Triple<Document, String, Watermark>>()

    override suspend fun prepareWatermarked(document: Document, fileName: String, watermark: Watermark): Result<String, DataError.Local> {
        gate?.await()
        failure?.let { return Result.Failure(it) }
        watermarked += Triple(document, fileName, watermark)
        return Result.Success("content://share/marked/$fileName")
    }

    override suspend fun clearAll() {
        clearCalls++
    }
}

class FakeDocumentFileLocator : DocumentFileLocator {
    override fun localPathOf(relativePath: String): String? =
        if (relativePath.startsWith("..")) null else "/data/files/$relativePath"

    override fun discardTemporary(localPath: String) = Unit
}

class FakeCategoryRepository(categories: List<Category> = predefinedCategories) : CategoryRepository {
    val categories = MutableStateFlow(categories)
    var createFailure: DataError.Local? = null
    var createGate: CompletableDeferred<Unit>? = null
    val createCalls = mutableListOf<Pair<String, CategoryIcon>>()
    var updateFailure: DataError.Local? = null
    var updateGate: CompletableDeferred<Unit>? = null
    val updateCalls = mutableListOf<Triple<CategoryId, String, CategoryIcon>>()
    var deleteFailure: DataError.Local? = null
    var deleteGate: CompletableDeferred<Unit>? = null
    val deleteCalls = mutableListOf<CategoryId>()
    var reorderFailure: DataError.Local? = null
    var reorderGate: CompletableDeferred<Unit>? = null
    val reorderCalls = mutableListOf<List<CategoryId>>()

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local> {
        createCalls += name to icon
        createGate?.await()
        createFailure?.let { return Result.Failure(it) }
        val created = Category.Custom(CategoryId(categories.value.size + 1L), name, icon)
        categories.value = categories.value + created
        return Result.Success(created)
    }

    override suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category, DataError.Local> {
        updateCalls += Triple(id, name, icon)
        updateGate?.await()
        updateFailure?.let { return Result.Failure(it) }
        val updated = when (val current = categories.value.first { it.id == id }) {
            is Category.Predefined -> current.copy(renamedTo = name)
            is Category.Custom -> Category.Custom(id, name, icon)
        }
        categories.value = categories.value.map { if (it.id == id) updated else it }
        return Result.Success(updated)
    }

    override suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local> {
        deleteCalls += id
        deleteGate?.await()
        deleteFailure?.let { return Result.Failure(it) }
        categories.value = categories.value.filterNot { it.id == id }
        return Result.Success(Unit)
    }

    override suspend fun reorderCategories(orderedIds: List<CategoryId>): EmptyResult<DataError.Local> {
        reorderCalls += orderedIds
        reorderGate?.await()
        reorderFailure?.let { return Result.Failure(it) }
        val stored = categories.value
        categories.value = orderedIds.map { id -> stored.first { it.id == id } }
        return Result.Success(Unit)
    }
}

class FakeCameraCaptureStore : CameraCaptureStore {
    var createResult: Result<String, DataError.Local> = Result.Success("content://captures/camera/photo_1.jpg")
    val urisWithContent = mutableSetOf<String>()
    val discarded = mutableListOf<String>()
    val sweptKeeping = mutableListOf<String?>()

    override suspend fun createTarget(suffix: String): Result<String, DataError.Local> = createResult

    override suspend fun hasContent(uri: String): Boolean = uri in urisWithContent

    override fun discard(uri: String) {
        discarded += uri
    }

    override suspend fun discardAllExcept(keepUri: String?) {
        sweptKeeping += keepUri
    }
}

class FakePhotoCropper : PhotoCropper {
    var result: Result<String, CropPhotoError> = Result.Success("content://captures/cropped.jpg")
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<Pair<String, CropRect>>()

    override suspend fun crop(sourceUri: String, rect: CropRect): Result<String, CropPhotoError> {
        calls += sourceUri to rect
        gate?.await()
        return result
    }
}

class FakePerspectiveCorrector : PerspectiveCorrector {
    var result: Result<String, ScanError> = Result.Success("content://captures/camera/corrected.jpg")
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<ScanPage>()

    override suspend fun correct(page: ScanPage): Result<String, ScanError> {
        calls += page
        gate?.await()
        return result
    }
}

class FakePdfComposer : PdfComposer {
    var result: Result<String, ComposePdfError> = Result.Success("content://captures/camera/pdf_1.pdf")
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<List<PdfPage>>()

    override suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError> {
        calls += pages
        gate?.await()
        return result
    }
}
