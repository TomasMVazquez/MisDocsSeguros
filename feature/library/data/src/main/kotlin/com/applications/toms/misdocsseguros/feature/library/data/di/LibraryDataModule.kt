package com.applications.toms.misdocsseguros.feature.library.data.di

import com.applications.toms.misdocsseguros.core.data.migration.DatabaseCipherMigration
import com.applications.toms.misdocsseguros.core.data.storage.EncryptedDatabaseStore
import com.applications.toms.misdocsseguros.core.data.storage.SqlCipherDatabaseStore
import com.applications.toms.misdocsseguros.core.security.database.DatabaseKeyProvider
import com.applications.toms.misdocsseguros.feature.library.data.local.LibraryDatabase
import com.applications.toms.misdocsseguros.feature.library.data.repository.DocumentIdGenerator
import com.applications.toms.misdocsseguros.feature.library.data.repository.FileStorageDocumentLocator
import com.applications.toms.misdocsseguros.feature.library.data.repository.RoomCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.data.repository.RoomDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.data.repository.UuidDocumentIdGenerator
import com.applications.toms.misdocsseguros.feature.library.data.source.ContentResolverSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.DocumentSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfInspector
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfRendererInspector
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlin.time.Clock
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val libraryDataModule = module {
    // Lambda overloads: these need platform objects or a factory call.
    single { LibraryDatabase.build(androidContext(), get<DatabaseKeyProvider>().passphrase()) }
    single<EncryptedDatabaseStore> { SqlCipherDatabaseStore(androidContext().getDatabasePath(LibraryDatabase.FILE_NAME)) }
    factoryOf(::DatabaseCipherMigration)
    single { get<LibraryDatabase>().documentDao() }
    single { get<LibraryDatabase>().categoryDao() }
    single<DocumentSourceReader> { ContentResolverSourceReader(androidContext().contentResolver) }
    single<PdfInspector> { PdfRendererInspector(androidContext().contentResolver) }
    single<Clock> { Clock.System }
    singleOf(::UuidDocumentIdGenerator) { bind<DocumentIdGenerator>() }
    singleOf(::RoomDocumentRepository) { bind<DocumentRepository>() }
    singleOf(::RoomCategoryRepository) { bind<CategoryRepository>() }
    singleOf(::FileStorageDocumentLocator) { bind<DocumentFileLocator>() }
}
