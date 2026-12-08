package com.applications.toms.misdocsseguros.feature.library.domain.model

/** [localPath] is absolute, unlike [Document.filePath], because image loaders need a real file. */
data class DocumentFile(val document: Document, val localPath: String)
