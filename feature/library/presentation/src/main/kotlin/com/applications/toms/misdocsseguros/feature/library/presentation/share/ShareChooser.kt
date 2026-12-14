package com.applications.toms.misdocsseguros.feature.library.presentation.share

import android.content.Context
import android.net.Uri
import androidx.core.app.ShareCompat
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** One file goes out as ACTION_SEND and several as ACTION_SEND_MULTIPLE; ShareCompat also grants read access to the URIs. */
internal fun Context.startShareChooser(files: List<ShareFile>) {
    val builder = ShareCompat.IntentBuilder(this)
        .setType(files.map { it.mimeType }.distinct().singleOrNull() ?: MIXED_MIME_TYPE)
        .setChooserTitle(getString(CoreUiR.string.library_share))
    files.forEach { builder.addStream(Uri.parse(it.uri)) }
    builder.startChooser()
}

private const val MIXED_MIME_TYPE = "*/*"
