package com.applications.toms.misdocsseguros.feature.library.domain.model

/** What the system tells about a picked file, before anything is copied. */
data class SourceInfo(val type: DocumentType, val displayName: String?)

/** A picked file that can be imported; [suggestedName] is null when there is no usable file name. */
data class ImportCandidate(val type: DocumentType, val suggestedName: String?)
