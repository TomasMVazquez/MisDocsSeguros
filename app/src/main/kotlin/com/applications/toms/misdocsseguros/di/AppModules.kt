package com.applications.toms.misdocsseguros.di

import com.applications.toms.misdocsseguros.core.data.di.coreDataModule
import com.applications.toms.misdocsseguros.core.security.di.coreSecurityModule
import com.applications.toms.misdocsseguros.feature.library.data.di.libraryDataModule
import com.applications.toms.misdocsseguros.feature.library.presentation.di.libraryPresentationModule

/** Single list used by both the Application and KoinGraphVerificationTest. */
val appModules = listOf(
    coreSecurityModule,
    coreDataModule,
    libraryDataModule,
    libraryPresentationModule,
)
