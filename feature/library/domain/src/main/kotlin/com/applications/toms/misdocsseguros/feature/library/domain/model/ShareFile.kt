package com.applications.toms.misdocsseguros.feature.library.domain.model

/** A decrypted copy of a document, ready to hand to another app. [uri] is a content URI. */
data class ShareFile(val uri: String, val displayName: String, val mimeType: String)
