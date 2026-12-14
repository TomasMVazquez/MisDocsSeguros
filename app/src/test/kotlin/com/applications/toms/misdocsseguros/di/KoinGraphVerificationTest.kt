package com.applications.toms.misdocsseguros.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import java.io.File
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinGraphVerificationTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verifyKoinAppGraph() {
        module { includes(appModules) }.verify(
            // Provided by the platform: Context by androidContext(), File by Context.filesDir,
            // SavedStateHandle by the ViewModel store; String and List are NavKey arguments (parametersOf).
            extraTypes = listOf(Context::class, File::class, SavedStateHandle::class, String::class, List::class),
        )
    }
}
