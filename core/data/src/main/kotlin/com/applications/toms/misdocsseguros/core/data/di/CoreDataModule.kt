package com.applications.toms.misdocsseguros.core.data.di

import com.applications.toms.misdocsseguros.core.data.dispatchers.DefaultAppDispatchers
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.LogErrorReporter
import com.applications.toms.misdocsseguros.core.data.storage.AppLockSettingsStore
import com.applications.toms.misdocsseguros.core.data.storage.DataStoreFactory
import com.applications.toms.misdocsseguros.core.data.storage.DocumentsEncryptionStore
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.core.security.migration.EncryptionFileStore
import com.applications.toms.misdocsseguros.core.security.migration.MigrateEncryptionUseCase
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettingsRepository
import com.applications.toms.misdocsseguros.core.domain.lock.MarkWelcomeSeenUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.ObserveAppLockSettingsUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.SetAppLockEnabledUseCase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::DefaultAppDispatchers) { bind<AppDispatchers>() }
    singleOf(::LogErrorReporter) { bind<ErrorReporter>() }
    // Lambda overloads: these need platform Context or a factory call.
    single { DataStoreFactory.createPreferences(androidContext()) }
    singleOf(::AppLockSettingsStore) { bind<AppLockSettingsRepository>() }
    factoryOf(::ObserveAppLockSettingsUseCase)
    factoryOf(::SetAppLockEnabledUseCase)
    factoryOf(::MarkWelcomeSeenUseCase)
    single<EncryptionFileStore> { DocumentsEncryptionStore(androidContext().filesDir) }
    factory { MigrateEncryptionUseCase(store = get(), cipher = get<FileCipher>()) }
    single { FileStorage(rootDir = androidContext().filesDir, dispatchers = get(), errorReporter = get(), cipher = get(), tempDir = androidContext().cacheDir.resolve("viewer")) }
}
