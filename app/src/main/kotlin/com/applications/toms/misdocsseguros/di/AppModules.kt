package com.applications.toms.misdocsseguros.di

import com.applications.toms.misdocsseguros.core.data.di.coreDataModule
import com.applications.toms.misdocsseguros.core.security.di.coreSecurityModule

/** Single list used by both the Application and KoinGraphVerificationTest. */
val appModules = listOf(
    coreSecurityModule,
    coreDataModule,
)
