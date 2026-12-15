package com.applications.toms.misdocsseguros.window

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowSecurityPolicyTest {

    private val mainActivity = File("src/main/kotlin/com/applications/toms/misdocsseguros/MainActivity.kt").readText()

    private val onCreate: String
        get() = mainActivity
            .substringAfter("override fun onCreate").substringBefore("override fun onStart")

    @Test
    fun `given a release build, when onCreate runs, then the window is marked secure before drawing content`() {
        val flagIndex = onCreate.indexOf("FLAG_SECURE")
        val contentIndex = onCreate.indexOf("setContent")

        assertTrue("FLAG_SECURE missing in onCreate", flagIndex >= 0)
        assertTrue("FLAG_SECURE must be set before setContent", flagIndex < contentIndex)
    }

    @Test
    fun `given a debuggable build, when onCreate runs, then FLAG_SECURE is skipped so screenshots work`() {
        val guardIndex = onCreate.indexOf("if (!isDebuggable)")
        val flagIndex = onCreate.indexOf("FLAG_SECURE")

        assertTrue("FLAG_SECURE must sit inside the isDebuggable guard", guardIndex in 0 until flagIndex)
        assertTrue(mainActivity.contains("applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE"))
    }
}
