package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.image.WatermarkRenderer
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore
import com.applications.toms.misdocsseguros.core.domain.result.map
import java.io.File
import java.util.UUID
import kotlinx.coroutines.withContext

/** Copies live under `cacheDir/share`, the only other folder `camera_paths.xml` shares through the FileProvider. */
class FileProviderShareFileStore(
    cacheDir: File,
    private val fileStorage: FileStorage,
    private val dispatchers: AppDispatchers,
    private val renderer: WatermarkRenderer,
    private val uriFor: (File) -> String,
) : ShareFileStore {

    private val shareDir = File(cacheDir, SHARE_FOLDER)

    // Each copy gets its own folder so two documents (or two shares) with the same name never overwrite each other.
    override suspend fun prepare(document: Document, fileName: String): Result<String, DataError.Local> {
        val folder = File(shareDir, UUID.randomUUID().toString())
        val target = File(folder, fileName)
        return fileStorage.decryptTo(document.filePath, target).map { uriFor(target) }.also { if (it is Result.Failure) folder.deleteRecursively() }
    }

    override suspend fun prepareWatermarked(document: Document, fileName: String, watermark: Watermark): Result<String, DataError.Local> =
        TODO("TDD RED")

    override suspend fun clearAll() {
        withContext(dispatchers.io) { shareDir.deleteRecursively() }
    }

    private companion object {
        const val SHARE_FOLDER = "share"
    }
}
