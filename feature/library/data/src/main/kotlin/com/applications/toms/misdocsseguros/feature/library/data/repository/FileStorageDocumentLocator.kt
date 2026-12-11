package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator

class FileStorageDocumentLocator(private val fileStorage: FileStorage) : DocumentFileLocator {
    override fun localPathOf(relativePath: String): String? = fileStorage.pathOf(relativePath)

    override fun discardTemporary(localPath: String) = fileStorage.discardTemporary(localPath)
}
