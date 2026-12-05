package com.applications.toms.misdocsseguros.core.data.error

import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import java.io.FileNotFoundException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Boundary for every local Room/DataStore/File operation: expected failures become
 * typed [DataError.Local] values and raw exception messages never reach :presentation.
 */
suspend inline fun <T> safeLocalCall(
    errorReporter: ErrorReporter,
    crossinline action: suspend () -> T,
): Result<T, DataError.Local> = try {
    Result.Success(action())
} catch (e: CancellationException) {
    throw e
} catch (e: SQLiteFullException) {
    Result.Failure(DataError.Local.DISK_FULL)
} catch (e: SQLiteException) {
    errorReporter.recordNonFatal(e, tag = "sqlite_error")
    Result.Failure(DataError.Local.CORRUPTED)
} catch (e: SecurityException) {
    Result.Failure(DataError.Local.PERMISSION_DENIED)
} catch (e: FileNotFoundException) {
    Result.Failure(DataError.Local.NOT_FOUND)
} catch (e: IOException) {
    errorReporter.recordNonFatal(e, tag = "local_io")
    Result.Failure(DataError.Local.UNKNOWN)
} catch (e: Exception) {
    errorReporter.recordNonFatal(e, tag = "local_unknown")
    Result.Failure(DataError.Local.UNKNOWN)
}
