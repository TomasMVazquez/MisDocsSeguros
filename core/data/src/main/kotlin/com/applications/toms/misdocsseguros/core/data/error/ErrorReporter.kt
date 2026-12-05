package com.applications.toms.misdocsseguros.core.data.error

/** Internal non-fatal telemetry. Implementations must never send data off the device (ADR-0002). */
interface ErrorReporter {
    fun recordNonFatal(throwable: Throwable, tag: String)
}
