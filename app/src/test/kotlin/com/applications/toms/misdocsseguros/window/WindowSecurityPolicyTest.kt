package com.applications.toms.misdocsseguros.window

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowSecurityPolicyTest {

    @Test
    fun `main activity marks its window secure before drawing content`() {
        val source = File("src/main/kotlin/com/applications/toms/misdocsseguros/MainActivity.kt").readText()
        val onCreate = source.substringAfter("override fun onCreate").substringBefore("override fun onStart")

        val flagIndex = onCreate.indexOf("FLAG_SECURE")
        val contentIndex = onCreate.indexOf("setContent")

        assertTrue("FLAG_SECURE missing in onCreate", flagIndex >= 0)
        assertTrue("FLAG_SECURE must be set before setContent", flagIndex < contentIndex)
    }
}
