package com.applications.toms.misdocsseguros.di

import com.applications.toms.misdocsseguros.core.data.di.coreDataModule
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.core.security.di.coreSecurityModule
import com.applications.toms.misdocsseguros.feature.library.data.di.libraryDataModule
import com.applications.toms.misdocsseguros.feature.library.presentation.di.libraryPresentationModule
import com.applications.toms.misdocsseguros.feature.library.presentation.image.DocumentDecrypter
import org.koin.dsl.module

/** Binds the presentation's decrypter to the file cipher, so the presentation never imports the key. */
private val documentDecrypterModule = module {
    single { DocumentDecrypter { input, output -> get<FileCipher>().decrypt(input, output) } }
}

/** Single list used by both the Application and KoinGraphVerificationTest. */
val appModules = listOf(
    coreSecurityModule,
    coreDataModule,
    libraryDataModule,
    libraryPresentationModule,
    documentDecrypterModule,
)
