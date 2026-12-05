package com.applications.toms.misdocsseguros.di

import com.applications.toms.misdocsseguros.core.data.di.coreDataModule

/** Single list used by both the Application and KoinGraphVerificationTest. */
val appModules = listOf(
    coreDataModule,
)
