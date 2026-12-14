package com.applications.toms.misdocsseguros.feature.library.data.di

import com.applications.toms.misdocsseguros.core.data.migration.DatabaseCipherMigration
import com.applications.toms.misdocsseguros.core.data.storage.EncryptedDatabaseStore
import com.applications.toms.misdocsseguros.core.data.storage.SqlCipherDatabaseStore
import com.applications.toms.misdocsseguros.core.security.database.DatabaseKeyProvider
import com.applications.toms.misdocsseguros.feature.library.data.image.AndroidPdfPlatform
import com.applications.toms.misdocsseguros.feature.library.data.image.AndroidScanPlatform
import com.applications.toms.misdocsseguros.feature.library.data.image.AndroidWatermarkRenderer
import com.applications.toms.misdocsseguros.feature.library.data.image.BitmapPhotoCropper
import com.applications.toms.misdocsseguros.feature.library.data.image.MatrixPerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.data.image.PdfDocumentComposer
import com.applications.toms.misdocsseguros.feature.library.data.local.LibraryDatabase
import com.applications.toms.misdocsseguros.feature.library.data.repository.DocumentIdGenerator
import com.applications.toms.misdocsseguros.feature.library.data.repository.FileProviderCameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.data.repository.FileProviderShareFileStore
import com.applications.toms.misdocsseguros.feature.library.data.repository.FileStorageDocumentLocator
import com.applications.toms.misdocsseguros.feature.library.data.repository.RoomCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.data.repository.RoomDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.data.repository.UuidDocumentIdGenerator
import com.applications.toms.misdocsseguros.feature.library.data.source.ContentResolverSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.DocumentSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfInspector
import com.applications.toms.misdocsseguros.feature.library.data.source.PdfRendererInspector
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PdfComposer
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PhotoCropper
import com.applications.toms.misdocsseguros.feature.library.domain.repository.ShareFileStore
import android.content.Context
import androidx.core.content.FileProvider
import kotlin.time.Clock
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

private fun Context.fileProviderAuthority() = "$packageName.camerafiles"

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
    single<CameraCaptureStore> {
        val context = androidContext()
        val authority = context.fileProviderAuthority()
        FileProviderCameraCaptureStore(
            cacheDir = context.cacheDir,
            authority = authority,
            dispatchers = get(),
            errorReporter = get(),
            uriFor = { file -> FileProvider.getUriForFile(context, authority, file).toString() },
        )
    }
    single<ShareFileStore> {
        val context = androidContext()
        val authority = context.fileProviderAuthority()
        FileProviderShareFileStore(
            cacheDir = context.cacheDir,
            fileStorage = get(),
            dispatchers = get(),
            renderer = AndroidWatermarkRenderer(get()),
            uriFor = { file -> FileProvider.getUriForFile(context, authority, file).toString() },
        )
    }
    single<PhotoCropper> { BitmapPhotoCropper(androidContext().contentResolver, get(), get(), get()) }
    single<PerspectiveCorrector> { MatrixPerspectiveCorrector(AndroidScanPlatform(androidContext().contentResolver), get(), get(), get()) }
    single<PdfComposer> {
        PdfDocumentComposer(get(), get(), AndroidPdfPlatform(androidContext().contentResolver), get(), get(), get())
    }
    singleOf(::FileStorageDocumentLocator) { bind<DocumentFileLocator>() }
}
