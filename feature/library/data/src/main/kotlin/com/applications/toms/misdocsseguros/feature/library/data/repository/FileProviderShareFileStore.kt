package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore
import java.io.File
import kotlinx.coroutines.withContext

/** Copies live under `cacheDir/share`, the only other folder `camera_paths.xml` shares through the FileProvider. */
class FileProviderShareFileStore(
    cacheDir: File,
    private val fileStorage: FileStorage,
    private val dispatchers: AppDispatchers,
    private val uriFor: (File) -> String,
) : ShareFileStore {

    private val shareDir = File(cacheDir, SHARE_FOLDER)

    override suspend fun prepare(document: Document, fileName: String): Result<String, DataError.Local> = TODO("TDD RED")

    override suspend fun clearAll(): Unit = TODO("TDD RED")

    private companion object {
        const val SHARE_FOLDER = "share"
    }
}
