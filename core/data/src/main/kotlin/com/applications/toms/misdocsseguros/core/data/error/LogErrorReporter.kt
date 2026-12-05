package com.applications.toms.misdocsseguros.core.data.error

import android.util.Log

/**
 * Writes only the tag and exception type to Logcat: exception messages may contain
 * file names or paths of the user's documents (PII), so they are never logged.
 */
internal class LogErrorReporter : ErrorReporter {
    override fun recordNonFatal(throwable: Throwable, tag: String) {
        Log.w(LOG_TAG, "$tag: ${throwable::class.java.simpleName}")
    }

    private companion object {
        const val LOG_TAG = "MisDocsSeguros"
    }
}
