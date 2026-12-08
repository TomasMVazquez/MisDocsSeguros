package com.applications.toms.misdocsseguros.core.data.error

import org.junit.Test

class LogErrorReporterTest {

    @Test
    fun `given a non-fatal error, when it is recorded, then reporting does not throw`() {
        // Given
        val reporter = LogErrorReporter()
        val error = IllegalStateException("/data/user/0/docs/passport.pdf")

        // When
        reporter.recordNonFatal(error, tag = "FileStorage")

        // Then: reaching this line means the report never breaks the caller.
    }
}
