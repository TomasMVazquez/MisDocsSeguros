package com.applications.toms.misdocsseguros.core.data.di

import com.applications.toms.misdocsseguros.core.data.dispatchers.DefaultAppDispatchers
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.LogErrorReporter
import com.applications.toms.misdocsseguros.core.data.storage.DataStoreFactory
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::DefaultAppDispatchers) { bind<AppDispatchers>() }
    singleOf(::LogErrorReporter) { bind<ErrorReporter>() }
    // Lambda overloads: these need platform Context or a factory call.
    single { DataStoreFactory.createPreferences(androidContext()) }
    single { FileStorage(rootDir = androidContext().filesDir, dispatchers = get(), errorReporter = get(), cipher = get(), tempDir = androidContext().cacheDir.resolve("viewer")) }
}
