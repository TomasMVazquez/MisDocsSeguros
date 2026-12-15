package com.applications.toms.misdocsseguros.feature.library.domain.model

/** Content URI of the file the user picked, kept as a String so the domain stays free of Android types. */
@JvmInline
value class ImportSource(val uri: String)
